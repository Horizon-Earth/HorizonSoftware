package br.edu.principal.globo;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;

/**
 * Halo fino de atmosfera em volta do planeta. É um disco com gradiente por cima da cena 3D, calculado
 * para acompanhar exatamente a borda do planeta em qualquer zoom: transparente por dentro, um brilho
 * azul bem na borda e some para fora.
 */
public class CamadaAtmosfera extends Pane {

    /** O disco vai até 1,2 vezes o raio da borda do planeta. */
    private static final double ALCANCE = 1.2;

    private final Circle halo = new Circle();

    public CamadaAtmosfera() {
        setMouseTransparent(true);
        setPickOnBounds(false);
        Color azul = Color.web("#78afff");
        halo.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0.93 / ALCANCE, azul.deriveColor(0, 1, 1, 0.0)),
                new Stop(0.985 / ALCANCE, azul.deriveColor(0, 1, 1, 0.30)),
                new Stop(1.0 / ALCANCE, azul.deriveColor(0, 1, 1, 0.50)),
                new Stop(1.03 / ALCANCE, azul.deriveColor(0, 1, 1, 0.22)),
                new Stop(1.10 / ALCANCE, azul.deriveColor(0, 1, 1, 0.05)),
                new Stop(1.0, azul.deriveColor(0, 1, 1, 0.0))));
        getChildren().add(halo);
    }

    /** Roda a cada quadro: reposiciona o halo conforme o tamanho da cena e a distância da câmera. */
    public void atualizar(double largura, double altura, double distancia) {
        double limbo = ProjecaoGlobo.raioDoLimbo(Planeta.RAIO, distancia, altura);
        halo.setCenterX(largura / 2);
        halo.setCenterY(altura / 2);
        halo.setRadius(limbo * ALCANCE);
    }
}
