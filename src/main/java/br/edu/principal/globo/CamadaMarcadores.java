package br.edu.principal.globo;

import br.edu.principal.modelo.Desastre;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Animation;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Marcadores desenhados em 2D por cima do planeta 3D, posicionados pelas contas de ProjecaoGlobo.
 * O lugar escolhido ganha um ponto com um anel que pulsa e fica achatado perto da borda, como se estivesse
 * deitado na superfície. A mesma camada já sabe mostrar vários pontos coloridos, para o histórico de desastres.
 */
public class CamadaMarcadores extends Pane {

    private static final String COR_LUGAR = "#ffb547";

    private final Group lugar = new Group();
    private final Translate posicao = new Translate();
    private final Rotate giro = new Rotate();
    private final Scale achatar = new Scale(1, 1);
    private double latitude;
    private double longitude;
    private boolean temLugar;

    private final List<Desastre> desastres = new ArrayList<>();
    private final List<Circle> pontosDeDesastres = new ArrayList<>();

    public CamadaMarcadores() {
        setMouseTransparent(true);
        setPickOnBounds(false);

        Color cor = Color.web(COR_LUGAR);
        Circle anel = new Circle(11);
        anel.setFill(Color.TRANSPARENT);
        anel.setStroke(cor);
        anel.setStrokeWidth(2);
        Circle onda = new Circle(11);
        onda.setFill(Color.TRANSPARENT);
        onda.setStroke(cor);
        onda.setStrokeWidth(1.5);
        Circle ponto = new Circle(3.8, cor);
        ponto.setStroke(Color.web("#1a1200", 0.55));
        ponto.setStrokeWidth(1);
        lugar.getChildren().addAll(onda, anel, ponto);
        lugar.getTransforms().addAll(posicao, giro, achatar);
        lugar.setVisible(false);
        getChildren().add(lugar);

        // a onda cresce e some, de novo e de novo
        ScaleTransition cresce = new ScaleTransition(Duration.millis(1800), onda);
        cresce.setFromX(0.6);
        cresce.setFromY(0.6);
        cresce.setToX(2.4);
        cresce.setToY(2.4);
        cresce.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
        FadeTransition some = new FadeTransition(Duration.millis(1800), onda);
        some.setFromValue(0.85);
        some.setToValue(0.0);
        ParallelTransition pulso = new ParallelTransition(cresce, some);
        pulso.setCycleCount(Animation.INDEFINITE);
        pulso.play();
    }

    // ---------------------------------------------------------------- o lugar escolhido

    public void definirLugar(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.temLugar = true;
    }

    public void limparLugar() {
        temLugar = false;
        lugar.setVisible(false);
    }

    // ---------------------------------------------------------------- vários pontos (histórico de desastres)

    /** Mostra vários desastres como pontos coloridos no planeta. Troca os que já estavam. */
    public void mostrarDesastres(List<Desastre> novos) {
        limparDesastres();
        desastres.addAll(novos);
        for (Desastre d : novos) {
            Circle c = new Circle(3.2, Color.web(d.tipo().cor()));
            c.setStroke(Color.web("#000000", 0.5));
            c.setStrokeWidth(0.8);
            c.setVisible(false);
            pontosDeDesastres.add(c);
            getChildren().add(c);
        }
    }

    public void limparDesastres() {
        getChildren().removeAll(pontosDeDesastres);
        pontosDeDesastres.clear();
        desastres.clear();
    }

    // ---------------------------------------------------------------- a cada quadro

    public void atualizar(CameraOrbital camera, double largura, double altura) {
        double yaw = camera.yaw();
        double pitch = camera.pitch();
        double distancia = camera.distancia();

        if (temLugar) {
            ProjecaoGlobo.Ponto p = ProjecaoGlobo.projetar(latitude, longitude, Planeta.RAIO, yaw, pitch, distancia, largura, altura);
            lugar.setVisible(p.visivel());
            if (p.visivel()) {
                posicao.setX(p.x());
                posicao.setY(p.y());
                // o anel é um círculo deitado na superfície: perto da borda ele fica achatado na direção do centro
                giro.setAngle(Math.toDegrees(Math.atan2(p.y() - altura / 2, p.x() - largura / 2)));
                achatar.setX(Math.max(0.18, p.frente()));
                lugar.setOpacity(Math.min(1, p.frente() / 0.2));
            }
        }

        for (int i = 0; i < desastres.size(); i++) {
            Desastre d = desastres.get(i);
            Circle c = pontosDeDesastres.get(i);
            ProjecaoGlobo.Ponto p = ProjecaoGlobo.projetar(d.latitude(), d.longitude(), Planeta.RAIO, yaw, pitch, distancia, largura, altura);
            c.setVisible(p.visivel());
            if (p.visivel()) {
                c.setCenterX(p.x());
                c.setCenterY(p.y());
                c.setOpacity(Math.min(1, p.frente() / 0.2));
            }
        }
    }
}
