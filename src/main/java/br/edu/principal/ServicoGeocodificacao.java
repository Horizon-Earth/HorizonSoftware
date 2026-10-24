package br.edu.principal;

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
 * Transforma o texto digitado em cidades com coordenadas, usando o Open-Meteo.
 *
 * Regra da busca: é preciso digitar o PAÍS e o lugar. Só "Brasil" ou só "França" não vale.
 * Exemplos que valem: "França Paris", "Brasil Ceará Fortaleza", "Paris França".
 * Os resultados são sempre cidades ou municípios, nunca países nem estados inteiros.
 */
public class ServicoGeocodificacao {

    private static final String ENDERECO = "https://geocoding-api.open-meteo.com/v1/search";
    private static final int MAXIMO_RESULTADOS = 8;
    private static final Set<String> LIGACOES = Set.of("de", "do", "da", "dos", "das", "e");

    static final String AVISO_FORMATO = "Digite o país e a cidade, por exemplo: França Paris ou Brasil Ceará Fortaleza.";
    static final String AVISO_NENHUM = "Nenhuma cidade encontrada. Use País Cidade (França Paris) ou País Estado Cidade (Brasil Ceará Fortaleza).";

    /** Um resultado do Open-Meteo, com os dados extras usados só para filtrar. */
    record Candidato(Local local, String tipo, String codigoPais, String regiao) {
    }

    public CompletableFuture<ResultadoBusca> buscar(String texto) {
        List<String> palavras = palavras(texto);
        if (palavras.size() < 2) {
            return CompletableFuture.completedFuture(new ResultadoBusca(List.of(), AVISO_FORMATO));
        }

        // Não sabemos qual parte do texto é a cidade, então testamos o fim ("Brasil Ceará Fortaleza")
        // e o começo ("Paris França"). As outras palavras precisam bater com o país e o estado.
        List<CompletableFuture<List<Local>>> consultas = new ArrayList<>();
        for (int[] d : divisoes(palavras.size())) {
            String nome = String.join(" ", palavras.subList(d[0], d[1]));
            List<String> contexto = new ArrayList<>(palavras.subList(0, d[0]));
            contexto.addAll(palavras.subList(d[1], palavras.size()));
            consultas.add(ClienteHttp.baixar(uri(nome))
                    .thenApply(json -> filtrar(interpretar(json), contexto))
                    .handle((lista, erro) -> erro == null ? lista : null));
        }
        return CompletableFuture.allOf(consultas.toArray(new CompletableFuture[0])).thenApply(v -> reunir(consultas));
    }

    static ResultadoBusca reunir(List<CompletableFuture<List<Local>>> consultas) {
        List<Local> todos = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        int falhas = 0;
        for (CompletableFuture<List<Local>> consulta : consultas) {
            List<Local> lista = consulta.join();
            if (lista == null) {
                falhas++;
                continue;
            }
            for (Local l : lista) {
                if (vistos.add(normalizar(l.rotulo()))) {
                    todos.add(l);
                }
            }
        }
        if (falhas == consultas.size()) {
            throw new CompletionException(new IOException("Sem conexão com o serviço de busca"));
        }
        if (todos.isEmpty()) {
            return new ResultadoBusca(List.of(), AVISO_NENHUM);
        }
        return new ResultadoBusca(new ArrayList<>(todos.subList(0, Math.min(MAXIMO_RESULTADOS, todos.size()))), null);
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

    /** Intervalos [início, fim) de palavras que podem ser o nome da cidade: o fim do texto e o começo, de 1 a 3 palavras. */
    static List<int[]> divisoes(int total) {
        List<int[]> divisoes = new ArrayList<>();
        int maximo = Math.min(3, total - 1);
        for (int k = 1; k <= maximo; k++) {
            divisoes.add(new int[]{total - k, total});
        }
        for (int k = 1; k <= maximo; k++) {
            divisoes.add(new int[]{0, k});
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

    /** Fica só com cidades e municípios cujo país (e estado, se digitado) batem com o resto do texto. */
    static List<Local> filtrar(List<Candidato> candidatos, List<String> contexto) {
        List<Local> aprovados = new ArrayList<>();
        for (Candidato c : candidatos) {
            if (ehCidade(c.tipo()) && contextoBate(contexto, c)) {
                aprovados.add(c.local());
            }
        }
        return aprovados;
    }

    /** Cidades e municípios sim; países (PCL), estados (ADM1) e regiões não. */
    static boolean ehCidade(String tipo) {
        if (tipo == null) {
            return true;
        }
        return tipo.startsWith("PPL") || tipo.equals("ADM2") || tipo.equals("ADM3") || tipo.equals("ADM4");
    }

    /** Pelo menos uma palavra do contexto precisa ser o país, e as demais o estado ou o município. */
    static boolean contextoBate(List<String> contexto, Candidato c) {
        String pais = normalizar(c.local().pais());
        String codigo = normalizar(c.codigoPais());
        String estado = normalizar(c.local().estado());
        String regiao = normalizar(c.regiao());
        boolean achouPais = false;
        for (String palavra : contexto) {
            String p = normalizar(palavra);
            if (p.length() < 2 || LIGACOES.contains(p)) {
                continue;
            }
            boolean noPais = p.equals(codigo) || pais.contains(p);
            boolean noResto = estado.contains(p) || regiao.contains(p);
            if (noPais) {
                achouPais = true;
            } else if (!noResto) {
                return false;
            }
        }
        return achouPais;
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
