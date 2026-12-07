package br.edu.principal.visao;

import br.edu.principal.modelo.Local;
import br.edu.principal.servico.CidadesPopulares;
import br.edu.principal.servico.HistoricoBuscas;
import br.edu.principal.servico.ServicoGeocodificacao;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Caixa de busca de cidades, no estilo dos apps de clima:
 * com a caixa vazia mostra as cidades recentes e algumas populares;
 * enquanto a pessoa digita, mostra as cidades que combinam, cada uma com estado e país.
 */
public class BarraBusca extends VBox {

    private static final String ESTILO_CAMPO = "-fx-background-color: rgba(20,38,77,0.92); -fx-text-fill: #eaf2ff;"
            + " -fx-prompt-text-fill: #8190ad; -fx-font-size: 15px; -fx-background-radius: 23; -fx-border-radius: 23;"
            + " -fx-border-color: #2c4478; -fx-padding: 0 44 0 18;";
    private static final String ESTILO_LINHA = "-fx-background-color: transparent; -fx-cursor: hand;";
    private static final String ESTILO_LINHA_ATIVA = "-fx-background-color: #2c4478; -fx-cursor: hand; -fx-background-radius: 8;";
    private static final double ALTURA_MAXIMA_LISTA = 380;

    /** Uma linha da lista: com ação dá para clicar; sem ação é só um título de seção ou uma mensagem. */
    private record Linha(String titulo, String subtitulo, Runnable acao, boolean secao) {
        static Linha cidade(Local l, Runnable acao) {
            return new Linha(l.nome(), l.subtitulo(), acao, false);
        }

        static Linha secao(String titulo) {
            return new Linha(titulo, null, null, true);
        }

        static Linha mensagem(String texto) {
            return new Linha(texto, null, null, false);
        }
    }

    private final ServicoGeocodificacao servico;
    private final HistoricoBuscas historico = new HistoricoBuscas();
    private final Consumer<Local> aoEscolher;
    private final TextField campo = new TextField();
    private final Button limparTexto = new Button("×");
    private final VBox lista = new VBox(2);
    private final ScrollPane rolagem = new ScrollPane(lista);
    private final PauseTransition espera = new PauseTransition(Duration.millis(300));
    private final List<Linha> clicaveis = new ArrayList<>();
    private final List<Node> nosClicaveis = new ArrayList<>();

    private boolean mudandoPorCodigo;
    private long busca;
    private int ativo = -1;

    public BarraBusca(ServicoGeocodificacao servico, Consumer<Local> aoEscolher) {
        this.servico = servico;
        this.aoEscolher = aoEscolher;
        setSpacing(6);
        setPickOnBounds(false);
        setPrefWidth(440);
        setMaxWidth(440);

        campo.setPromptText("Buscar uma cidade");
        campo.setPrefHeight(46);
        campo.setStyle(ESTILO_CAMPO);

        limparTexto.setStyle("-fx-background-color: transparent; -fx-text-fill: #9fb0cf; -fx-font-size: 20px;"
                + " -fx-cursor: hand; -fx-padding: 0 4 2 4;");
        limparTexto.setFocusTraversable(false);
        limparTexto.setVisible(false);
        limparTexto.setOnAction(e -> {
            limpar();
            campo.requestFocus();
            mostrarInicio();
        });
        StackPane caixa = new StackPane(campo, limparTexto);
        StackPane.setAlignment(limparTexto, Pos.CENTER_RIGHT);
        StackPane.setMargin(limparTexto, new Insets(0, 14, 0, 0));
        caixa.setPickOnBounds(false);

        lista.setPadding(new Insets(6));
        lista.setStyle("-fx-background-color: #14264d; -fx-background-radius: 14;");

        rolagem.setFitToWidth(true);
        rolagem.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rolagem.setStyle("-fx-background: transparent; -fx-background-color: transparent;"
                + " -fx-border-color: #2c4478; -fx-border-radius: 14; -fx-background-radius: 14;");
        rolagem.prefViewportHeightProperty().bind(Bindings.min(ALTURA_MAXIMA_LISTA, lista.heightProperty()));
        rolagem.setVisible(false);
        rolagem.setManaged(false);

        getChildren().addAll(caixa, rolagem);

        espera.setOnFinished(e -> pesquisar());
        campo.textProperty().addListener((obs, antes, depois) -> {
            limparTexto.setVisible(!depois.isEmpty());
            if (!mudandoPorCodigo) {
                aoMudarTexto();
            }
        });
        // os nomes dos lugares só aparecem quando a pessoa CLICA na caixa (nunca sozinhos, nem ao abrir o programa)
        campo.setFocusTraversable(false);
        campo.setOnMousePressed(e -> campo.requestFocus());
        campo.setOnMouseClicked(e -> {
            if (!rolagem.isVisible()) {
                campo.selectAll();
                mostrarInicio();
            }
        });
        // clicar em qualquer outro lugar fecha a lista
        sceneProperty().addListener((obs, antiga, cena) -> {
            if (cena != null) {
                cena.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
                    if (rolagem.isVisible() && !clicouAqui(e)) {
                        esconderLista();
                    }
                });
            }
        });

        campo.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                if (!clicaveis.isEmpty()) {
                    clicaveis.get(ativo >= 0 ? ativo : 0).acao().run();
                } else {
                    espera.stop();
                    pesquisar();
                }
            } else if (e.getCode() == KeyCode.DOWN) {
                if (!rolagem.isVisible() && campo.getText().isBlank()) {
                    mostrarInicio();
                } else {
                    mover(1);
                }
                e.consume();
            } else if (e.getCode() == KeyCode.UP) {
                mover(-1);
                e.consume();
            } else if (e.getCode() == KeyCode.ESCAPE) {
                esconderLista();
            }
        });
    }

    /** Apaga o texto e fecha a lista. */
    public void limpar() {
        definirTexto("");
        busca++;
        espera.stop();
        esconderLista();
    }

    // ---------------------------------------------------------------- o que mostrar

    /** Caixa vazia: recentes (se houver) e cidades populares. */
    private void mostrarInicio() {
        busca++;
        espera.stop();
        List<Linha> linhas = new ArrayList<>();
        List<Local> recentes = historico.recentes();
        if (!recentes.isEmpty()) {
            linhas.add(Linha.secao("Recentes"));
            for (Local l : recentes) {
                linhas.add(Linha.cidade(l, () -> escolher(l)));
            }
        }
        linhas.add(Linha.secao("Cidades populares"));
        for (Local l : CidadesPopulares.LISTA) {
            linhas.add(Linha.cidade(l, () -> escolher(l)));
        }
        mostrar(linhas);
    }

    private void aoMudarTexto() {
        busca++;
        espera.stop();
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            mostrarInicio();
        } else if (texto.length() < 2) {
            mostrar(List.of(Linha.mensagem(ServicoGeocodificacao.AVISO_CURTO)));
        } else {
            espera.playFromStart();
        }
    }

    private void pesquisar() {
        String texto = campo.getText();
        long minha = ++busca;
        if (clicaveis.isEmpty()) {
            mostrar(List.of(Linha.mensagem("Buscando…")));
        }
        servico.buscar(texto).whenComplete((resultado, erro) -> Platform.runLater(() -> {
            if (minha != busca) {
                return; // chegou depois de o usuário já ter digitado outra coisa
            }
            List<Linha> linhas = new ArrayList<>();
            if (erro != null) {
                linhas.add(Linha.mensagem("Não foi possível buscar. Verifique a internet."));
            } else if (resultado.aviso() != null) {
                linhas.add(Linha.mensagem(resultado.aviso()));
            } else {
                for (Local l : resultado.lugares()) {
                    linhas.add(Linha.cidade(l, () -> escolher(l)));
                }
            }
            mostrar(linhas);
        }));
    }

    private void escolher(Local local) {
        espera.stop();
        busca++;
        historico.registrar(local);
        definirTexto(local.rotulo());
        esconderLista();
        aoEscolher.accept(local);
    }

    // ---------------------------------------------------------------- desenho da lista

    private void mostrar(List<Linha> itens) {
        lista.getChildren().clear();
        clicaveis.clear();
        nosClicaveis.clear();
        ativo = -1;
        for (Linha l : itens) {
            boolean clicavel = l.acao() != null;
            Label titulo;
            if (l.secao()) {
                titulo = texto(l.titulo(), 12, FontWeight.BOLD, "#6fa8ff");
            } else {
                titulo = texto(l.titulo(), clicavel ? 15 : 14, clicavel ? FontWeight.BOLD : FontWeight.NORMAL, clicavel ? "#eaf2ff" : "#9fb0cf");
            }
            titulo.setWrapText(true);
            titulo.setMaxWidth(400);
            VBox no = new VBox(1, titulo);
            if (l.subtitulo() != null && !l.subtitulo().isEmpty()) {
                no.getChildren().add(texto(l.subtitulo(), 12, FontWeight.NORMAL, "#9fb0cf"));
            }
            no.setPadding(l.secao() ? new Insets(8, 12, 2, 12) : new Insets(7, 12, 7, 12));
            if (clicavel) {
                final int indice = clicaveis.size();
                no.setStyle(ESTILO_LINHA);
                no.setOnMouseEntered(e -> destacar(indice));
                no.setOnMouseClicked(e -> l.acao().run());
                clicaveis.add(l);
                nosClicaveis.add(no);
            }
            lista.getChildren().add(no);
        }
        rolagem.setVvalue(0);
        rolagem.setVisible(true);
        rolagem.setManaged(true);
    }

    private void mover(int passo) {
        if (clicaveis.isEmpty()) {
            return;
        }
        int novo = ativo + passo;
        if (novo < 0) novo = clicaveis.size() - 1;
        if (novo >= clicaveis.size()) novo = 0;
        destacar(novo);
        deixarVisivel(nosClicaveis.get(novo));
    }

    private void destacar(int indice) {
        if (ativo >= 0 && ativo < nosClicaveis.size()) {
            nosClicaveis.get(ativo).setStyle(ESTILO_LINHA);
        }
        ativo = indice;
        nosClicaveis.get(indice).setStyle(ESTILO_LINHA_ATIVA);
    }

    /** Rola a lista até a linha ficar à vista (usado com as setas do teclado). */
    private void deixarVisivel(Node no) {
        double conteudo = lista.getHeight();
        double visivel = rolagem.getViewportBounds().getHeight();
        if (conteudo <= visivel) {
            return;
        }
        double topo = rolagem.getVvalue() * (conteudo - visivel);
        double yNo = no.getBoundsInParent().getMinY();
        double fimNo = no.getBoundsInParent().getMaxY();
        if (yNo < topo) {
            rolagem.setVvalue(yNo / (conteudo - visivel));
        } else if (fimNo > topo + visivel) {
            rolagem.setVvalue((fimNo - visivel) / (conteudo - visivel));
        }
    }

    /** O clique foi dentro da barra de busca (caixa, lista ou botão de limpar)? */
    private boolean clicouAqui(MouseEvent e) {
        if (e.getTarget() instanceof Node alvo) {
            for (Node n = alvo; n != null; n = n.getParent()) {
                if (n == this) {
                    return true;
                }
            }
        }
        return false;
    }

    private void esconderLista() {
        clicaveis.clear();
        nosClicaveis.clear();
        ativo = -1;
        rolagem.setVisible(false);
        rolagem.setManaged(false);
    }

    private void definirTexto(String texto) {
        mudandoPorCodigo = true;
        campo.setText(texto);
        campo.positionCaret(texto.length());
        mudandoPorCodigo = false;
        limparTexto.setVisible(!texto.isEmpty());
    }

    private static Label texto(String t, double tamanho, FontWeight peso, String cor) {
        Label l = new Label(t);
        l.setFont(Font.font(null, peso, tamanho));
        l.setTextFill(Color.web(cor));
        return l;
    }
}
