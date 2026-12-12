package loginsystem.ui;

import java.net.URL;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import loginsystem.util.Recursos;

/**
 * Visual compartilhado entre TelaLogin e TelaCadastro: lado esquerdo do
 * card (imagem + marca), card central, fundo e configuração da janela.
 */
final class PainelMarca {

    static final String CAMINHO_ICONES = "resources/icons/";
    static final String CAMINHO_MAPA   = "resources/images/painel-espacial.png";

    private PainelMarca() {
    }

    /** Monta a janela em duas metades: autenticação à esquerda e painel espacial à direita. */
    static Scene criarCena(VBox formulario) {
        formulario.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(formulario, Priority.ALWAYS);

        StackPane painelEspacial = criarPainelEspacial();
        HBox layout = new HBox(formulario, painelEspacial);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        layout.getStyleClass().add("layout-login");

        StackPane raiz = new StackPane(layout);
        raiz.getStyleClass().add("fundo-janela");

        Scene cena = new Scene(raiz, 1200, 760);
        URL css = PainelMarca.class.getResource("/style.css");
        if (css != null) {
            cena.getStylesheets().add(css.toExternalForm());
        }
        return cena;
    }

    /** Aplica a cena na janela (ícone, título, tamanho mínimo). */
    static void exibir(Stage palco, Scene cena) {
        if (palco.getIcons().isEmpty()) {
            Image icone = Recursos.iconeJanela(CAMINHO_ICONES + "globo.png");
            if (icone != null) {
                palco.getIcons().add(icone);
            }
        }

        boolean jaVisivel = palco.isShowing();
        palco.setTitle("Horizon Earth");
        palco.setScene(cena);
        palco.setMinWidth(800);
        palco.setMinHeight(560);
        if (!jaVisivel) {
            palco.centerOnScreen();
            palco.show();
        }
    }

    // ==================== LADO DIREITO: PAINEL ESPACIAL ====================
    private static StackPane criarPainelEspacial() {
        ImageView painel = Recursos.carregarImagem(CAMINHO_MAPA);
        painel.setPreserveRatio(false);

        StackPane visual = new StackPane(painel);
        painel.fitWidthProperty().bind(visual.widthProperty());
        painel.fitHeightProperty().bind(visual.heightProperty().multiply(0.92));
        painel.setTranslateY(45);
        visual.getStyleClass().add("painel-espacial");
        visual.setMinSize(320, 560);
        visual.setPrefSize(600, 760);
        visual.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        HBox.setHgrow(visual, Priority.ALWAYS);
        return visual;
    }
}
