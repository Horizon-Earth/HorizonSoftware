package br.edu.principal.servico;

import br.edu.principal.modelo.Local;
import br.edu.principal.modelo.ResultadoBusca;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Busca de cidades pelo nome, como nos apps de clima: a pessoa digita o nome (mesmo pela metade)
 * e recebe as cidades que combinam, com estado e país. Usa a busca do Open-Meteo.
 *
 * Também entende texto com mais palavras, como "Santa Cruz Brasil" ou "Fortaleza Ceará":
 * as palavras que sobram servem para escolher o país ou o estado certo.
 * Os resultados são sempre cidades ou municípios, nunca países nem estados inteiros.
 */
public class ServicoGeocodificacao {

    private static final String ENDERECO = "https://geocoding-api.open-meteo.com/v1/search";
    private static final int MAXIMO_RESULTADOS = 8;
    private static final Set<String> LIGACOES = Set.of("de", "do", "da", "dos", "das", "e");

    public static final String AVISO_CURTO = "Digite pelo menos 2 letras.";
    static final String AVISO_REGIAO = "Isso é um país ou estado. Digite o nome de uma cidade, por exemplo: Fortaleza.";
    static final String AVISO_NENHUM = "Nenhuma cidade encontrada. Confira o nome ou acrescente o país, como \"Santa Cruz Brasil\".";

    /** Um resultado do Open-Meteo, com os dados extras usados só para filtrar. */
    record Candidato(Local local, String tipo, String codigoPais, String regiao) {
    }

    /** Resultado de uma consulta com contexto: as cidades achadas e se apareceu algum país ou estado. */
    record Parcial(List<Local> cidades, boolean achouRegiao) {
    }

    public CompletableFuture<ResultadoBusca> buscar(String texto) {
        String termo = texto == null ? "" : texto.trim();
        if (termo.length() < 2) {
            return CompletableFuture.completedFuture(new ResultadoBusca(List.of(), AVISO_CURTO));
        }
        List<String> palavras = palavras(termo);

        // 1) O texto inteiro como nome de lugar ("São Paulo", "Rio de Janeiro", "Paris, França")
        return ClienteHttp.baixar(uri(termo)).thenCompose(json -> {
            List<Candidato> todos = interpretar(json);
            List<Local> cidades = soCidades(todos);
            if (!cidades.isEmpty() || palavras.size() < 2) {
                return CompletableFuture.completedFuture(montar(cidades, temRegiao(todos)));
            }
            // 2) Nada achado: talvez sobraram palavras de país ou estado ("Santa Cruz Brasil")
            return buscarComContexto(palavras);
        });
    }

    private CompletableFuture<ResultadoBusca> buscarComContexto(List<String> palavras) {
        List<CompletableFuture<Parcial>> consultas = new ArrayList<>();
        for (int[] d : divisoes(palavras.size())) {
            String nome = String.join(" ", palavras.subList(d[0], d[1]));
            List<String> contexto = new ArrayList<>(palavras.subList(0, d[0]));
            contexto.addAll(palavras.subList(d[1], palavras.size()));
            consultas.add(ClienteHttp.baixar(uri(nome))
                    .thenApply(json -> filtrar(interpretar(json), contexto))
                    .handle((parcial, erro) -> erro == null ? parcial : null));
        }
        return CompletableFuture.allOf(consultas.toArray(new CompletableFuture[0])).thenApply(v -> reunir(consultas));
    }

    static ResultadoBusca reunir(List<CompletableFuture<Parcial>> consultas) {
        List<Local> todos = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        boolean regiao = false;
        int falhas = 0;
        for (CompletableFuture<Parcial> consulta : consultas) {
            Parcial parcial = consulta.join();
            if (parcial == null) {
                falhas++;
                continue;
            }
            regiao |= parcial.achouRegiao();
            for (Local l : parcial.cidades()) {
                if (vistos.add(normalizar(l.rotulo()))) {
                    todos.add(l);
                }
            }
        }
        if (falhas == consultas.size()) {
            throw new CompletionException(new IOException("Sem conexão com o serviço de busca"));
        }
        return montar(todos, regiao);
    }

    private static ResultadoBusca montar(List<Local> cidades, boolean achouRegiao) {
        if (!cidades.isEmpty()) {
            return new ResultadoBusca(new ArrayList<>(cidades.subList(0, Math.min(MAXIMO_RESULTADOS, cidades.size()))), null);
        }
        return new ResultadoBusca(List.of(), achouRegiao ? AVISO_REGIAO : AVISO_NENHUM);
    }

    private static URI uri(String nome) {
        return URI.create(ENDERECO + "?name=" + URLEncoder.encode(nome, StandardCharsets.UTF_8)
                + "&count=20&language=pt&format=json");
    }

    /** Separa o texto em palavras (por espaço, vírgula ou ponto e vírgula). */
    static List<String> palavras(String texto) {
        List<String> palavras = new ArrayList<>();
        if (texto == null) {
            return palavras;
        }
        for (String p : texto.trim().split("[\\s,;]+")) {
            if (!p.isBlank()) {
                palavras.add(p);
            }
        }
        return palavras;
    }

    /** Intervalos [início, fim) de palavras que podem ser o nome da cidade: o começo e o fim do texto, de 1 a 3 palavras. */
    static List<int[]> divisoes(int total) {
        List<int[]> divisoes = new ArrayList<>();
        int maximo = Math.min(3, total - 1);
        for (int k = 1; k <= maximo; k++) {
            divisoes.add(new int[]{0, k});
        }
        for (int k = 1; k <= maximo; k++) {
            divisoes.add(new int[]{total - k, total});
        }
        return divisoes;
    }

    /** Lê o JSON da resposta. Quando nada é encontrado, a chave "results" nem existe. */
    static List<Candidato> interpretar(String json) {
        List<Candidato> candidatos = new ArrayList<>();
        JsonObject raiz = JsonParser.parseString(json).getAsJsonObject();
        if (!raiz.has("results") || raiz.get("results").isJsonNull()) {
            return candidatos;
        }
        for (JsonElement item : raiz.getAsJsonArray("results")) {
            JsonObject o = item.getAsJsonObject();
            if (!o.has("latitude") || !o.has("longitude")) {
                continue;
            }
            Local local = new Local(texto(o, "name"), texto(o, "admin1"), texto(o, "country"),
                    o.get("latitude").getAsDouble(), o.get("longitude").getAsDouble());
            candidatos.add(new Candidato(local, texto(o, "feature_code"), texto(o, "country_code"), texto(o, "admin2")));
        }
        return candidatos;
    }

    /** Só as cidades e municípios, sem repetidos. */
    static List<Local> soCidades(List<Candidato> candidatos) {
        List<Local> cidades = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        for (Candidato c : candidatos) {
            if (ehCidade(c.tipo()) && vistos.add(normalizar(c.local().rotulo()))) {
                cidades.add(c.local());
            }
        }
        return cidades;
    }

    static boolean temRegiao(List<Candidato> candidatos) {
        return candidatos.stream().anyMatch(c -> !ehCidade(c.tipo()));
    }

    /** Fica com as cidades cujo país ou estado combinam com as palavras que sobraram. */
    static Parcial filtrar(List<Candidato> candidatos, List<String> contexto) {
        List<Candidato> combinam = new ArrayList<>();
        for (Candidato c : candidatos) {
            if (contextoBate(contexto, c)) {
                combinam.add(c);
            }
        }
        return new Parcial(soCidades(combinam), temRegiao(combinam));
    }

    /** Cidades e municípios sim; países (PCL), estados (ADM1) e regiões não. */
    static boolean ehCidade(String tipo) {
        if (tipo == null) {
            return true;
        }
        return tipo.startsWith("PPL") || tipo.equals("ADM2") || tipo.equals("ADM3") || tipo.equals("ADM4");
    }

    /** Cada palavra que sobrou precisa ser parte do país, do código do país, do estado ou do município. */
    static boolean contextoBate(List<String> contexto, Candidato c) {
        String pais = normalizar(c.local().pais());
        String codigo = normalizar(c.codigoPais());
        String estado = normalizar(c.local().estado());
        String regiao = normalizar(c.regiao());
        for (String palavra : contexto) {
            String p = normalizar(palavra);
            if (p.length() < 2 || LIGACOES.contains(p)) {
                continue;
            }
            if (!(p.equals(codigo) || pais.contains(p) || estado.contains(p) || regiao.contains(p))) {
                return false;
            }
        }
        return true;
    }

    /** Minúsculas e sem acentos, para "Ceará" e "ceara" serem iguais. */
    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).trim();
    }

    private static String texto(JsonObject o, String chave) {
        JsonElement e = o.get(chave);
        return (e == null || e.isJsonNull()) ? null : e.getAsString();
    }
}
