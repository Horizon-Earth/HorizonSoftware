package loginsystem.util;

import java.io.InputStream;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Carrega imagens e ícones a partir dos recursos incluídos no JAR. */
public final class Recursos {

    private Recursos() {
    }

    public static ImageView criarIcone(String caminho, int largura, int altura) {
        Image imagem = carregar(caminho);
        if (imagem == null) {
            return new ImageView();
        }
        ImageView view = new ImageView(imagem);
        view.setFitWidth(largura);
        view.setFitHeight(altura);
        return view;
    }

    public static ImageView carregarImagem(String caminho) {
        Image imagem = carregar(caminho);
        return imagem == null ? new ImageView() : new ImageView(imagem);
    }

    public static Image iconeJanela(String caminho) {
        return carregar(caminho);
    }

    private static Image carregar(String caminho) {
        String recurso = caminho == null ? "" : caminho.replaceFirst("^resources/", "");
        if (!recurso.startsWith("/")) {
            recurso = "/" + recurso;
        }
        try (InputStream entrada = Recursos.class.getResourceAsStream(recurso)) {
            return entrada == null ? null : new Image(entrada);
        } catch (Exception erro) {
            return null;
        }
    }
}
