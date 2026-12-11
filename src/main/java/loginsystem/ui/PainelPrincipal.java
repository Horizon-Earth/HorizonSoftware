package loginsystem.ui;

import br.edu.principal.Main;
import com.mycompany.agendacontatos.App;
import java.io.IOException;
import java.net.URL;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import loginsystem.model.Sessao;

/**
 * Painel integrado mostrado após a autenticação.
 * O login, o globo 3D e a agenda ficam na mesma janela JavaFX.
 */
public class PainelPrincipal {

    private final Sessao sessao;
    private final Runnable acaoSair;

    public PainelPrincipal(Sessao sessao) {
        this(sessao, null);
    }

    public PainelPrincipal(Sessao sessao, Runnable acaoSair) {
        this.sessao = sessao;
        this.acaoSair = acaoSair;
    }

    public void mostrar(Stage stage) {
        Label titulo = new Label("Horizon Earth");
        titulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #eaf2ff;");

        Label usuario = new Label("Conectado como " + sessao.getUsuario()
                + " · sessão iniciada em " + sessao.getHorarioAcessoFormatado());
        usuario.setStyle("-fx-text-fill: #d5e2f1; -fx-font-size: 12px;");

        Button botaoSair = new Button("Sair");
        botaoSair.setStyle(
                "-fx-background-color: #9f3434;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 6;"
                + "-fx-cursor: hand;");
        botaoSair.setOnAction(e -> {
            if (acaoSair != null) {
                acaoSair.run();
            } else {
                stage.close();
                new TelaLogin(new Stage()).mostrar();
            }
        });

        VBox identidade = new VBox(5, titulo, usuario);
        identidade.setAlignment(Pos.CENTER_LEFT);
        HBox cabecalho = new HBox(18, identidade, botaoSair);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        cabecalho.setPadding(new Insets(14, 18, 14, 20));
        cabecalho.setStyle("-fx-background-color: #111820;");
        HBox.setHgrow(identidade, javafx.scene.layout.Priority.ALWAYS);

        Tab globo = new Tab("Globo 3D", Main.criarInterface());
        globo.setClosable(false);

        Tab agenda = new Tab("Agenda de contatos", criarAgenda());
        agenda.setClosable(false);

        TabPane abas = new TabPane(globo, agenda);
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane raiz = new BorderPane(abas);
        raiz.setTop(cabecalho);
        raiz.setStyle("-fx-background-color: #0b1118;");

        Scene cena = new Scene(raiz, 1200, 780);
        stage.setTitle("Horizon Earth");
        stage.setMinWidth(1000);
        stage.setMinHeight(680);
        stage.setResizable(true);
        stage.setScene(cena);
        stage.centerOnScreen();
        stage.show();
    }

    private Parent criarAgenda() {
        try {
            URL fxml = App.class.getResource("primary.fxml");
            if (fxml == null) {
                throw new IOException("Arquivo primary.fxml não foi encontrado no pacote da Agenda.");
            }
            FXMLLoader loader = new FXMLLoader(fxml);
            Parent raiz = loader.load();

            URL css = App.class.getResource("estilo.css");
            if (css != null) {
                raiz.getStylesheets().add(css.toExternalForm());
            }
            return raiz;
        } catch (IOException | RuntimeException erro) {
            Label mensagem = new Label("Não foi possível abrir a Agenda de Contatos.\n"
                    + erro.getMessage());
            mensagem.setWrapText(true);
            mensagem.setStyle("-fx-text-fill: #a32626; -fx-font-size: 14px;");
            VBox aviso = new VBox(mensagem);
            aviso.setPadding(new Insets(30));
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Agenda indisponível");
            alerta.setHeaderText("Falha ao carregar a interface da Agenda");
            alerta.setContentText(erro.getMessage());
            return aviso;
        }
    }
}
