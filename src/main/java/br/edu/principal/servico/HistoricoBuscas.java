package br.edu.principal.servico;

import br.edu.principal.modelo.Local;
import com.google.gson.Gson;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Guarda as últimas cidades escolhidas, em um arquivo na pasta do usuário, para aparecerem em "Recentes". */
public class HistoricoBuscas {

    private static final int MAXIMO = 5;

    private final Path arquivo;
    private final List<Local> lugares = new ArrayList<>();
    private final Gson gson = new Gson();

    public HistoricoBuscas() {
        this(Path.of(System.getProperty("user.home"), ".horizon-earth", "recentes.json"));
    }

    HistoricoBuscas(Path arquivo) {
        this.arquivo = arquivo;
        carregar();
    }

    public List<Local> recentes() {
        return List.copyOf(lugares);
    }

    /** Põe a cidade no topo da lista (sem repetir) e salva. */
    public void registrar(Local local) {
        lugares.removeIf(l -> mesmoLugar(l, local));
        lugares.add(0, local);
        while (lugares.size() > MAXIMO) {
            lugares.remove(lugares.size() - 1);
        }
        salvar();
    }

    private static boolean mesmoLugar(Local a, Local b) {
        return Math.abs(a.latitude() - b.latitude()) < 0.01 && Math.abs(a.longitude() - b.longitude()) < 0.01;
    }

    private void carregar() {
        try {
            if (Files.exists(arquivo)) {
                Local[] lidos = gson.fromJson(Files.readString(arquivo, StandardCharsets.UTF_8), Local[].class);
                if (lidos != null) {
                    for (Local l : lidos) {
                        if (l != null && l.nome() != null) {
                            lugares.add(l);
                        }
                    }
                }
            }
        } catch (Exception e) {
            lugares.clear(); // arquivo estragado: começa de novo, sem reclamar
        }
    }

    private void salvar() {
        try {
            Files.createDirectories(arquivo.getParent());
            Files.writeString(arquivo, gson.toJson(lugares), StandardCharsets.UTF_8);
        } catch (IOException e) {
            // não conseguir salvar os recentes não atrapalha o resto do programa
        }
    }
}
