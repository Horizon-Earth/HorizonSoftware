package br.edu.principal.globo;

import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

/**
 * Esfera própria, com o mapa colado do jeito certo (latitude linear na imagem).
 * A esfera pronta do JavaFX estica o mapa na vertical, e por isso um ponto com a latitude correta
 * caía ao lado da cidade desenhada. Aqui a imagem equirretangular (2:1) fica sem distorção.
 *
 * Direções (iguais às da esfera do JavaFX): norte = -Y, longitude 0 de frente para a câmera inicial (-Z),
 * leste = +X. Ponto de latitude lat e longitude lon: (cos(lat)·sen(lon), -sen(lat), -cos(lat)·cos(lon)).
 */
public final class EsferaTerra {

    private EsferaTerra() {
    }

    public static MeshView criar(double raio, int divisoesLongitude, int divisoesLatitude) {
        return new MeshView(criarMalha(raio, divisoesLongitude, divisoesLatitude));
    }

    static TriangleMesh criarMalha(double raio, int nLon, int nLat) {
        TriangleMesh malha = new TriangleMesh();

        // Pontos: 0 = polo norte, 1 = polo sul, depois os anéis de latitude (sem repetir a costura)
        malha.getPoints().addAll(0f, (float) -raio, 0f);
        malha.getPoints().addAll(0f, (float) raio, 0f);
        for (int i = 1; i < nLat; i++) {
            double lat = Math.PI / 2 - Math.PI * i / nLat;
            for (int j = 0; j < nLon; j++) {
                double lon = -Math.PI + 2 * Math.PI * j / nLon;
                malha.getPoints().addAll(
                        (float) (raio * Math.cos(lat) * Math.sin(lon)),
                        (float) (-raio * Math.sin(lat)),
                        (float) (-raio * Math.cos(lat) * Math.cos(lon)));
            }
        }

        // Coordenadas da imagem: u = (lon+180)/360 e v = 0,5 - lat/180, as duas lineares
        for (int i = 0; i <= nLat; i++) {
            for (int j = 0; j <= nLon; j++) {
                malha.getTexCoords().addAll((float) j / nLon, (float) i / nLat);
            }
        }

        // Faces: cada faixa vira dois triângulos (os polos têm só um)
        for (int i = 0; i < nLat; i++) {
            for (int j = 0; j < nLon; j++) {
                int a = ponto(i, j, nLon, nLat);
                int b = ponto(i, j + 1, nLon, nLat);
                int c = ponto(i + 1, j, nLon, nLat);
                int d = ponto(i + 1, j + 1, nLon, nLat);
                int ta = i * (nLon + 1) + j;
                int tb = ta + 1;
                int tc = (i + 1) * (nLon + 1) + j;
                int td = tc + 1;
                if (i != 0) {
                    malha.getFaces().addAll(a, ta, c, tc, b, tb);
                    malha.getFaceSmoothingGroups().addAll(1);
                }
                if (i != nLat - 1) {
                    malha.getFaces().addAll(b, tb, c, tc, d, td);
                    malha.getFaceSmoothingGroups().addAll(1);
                }
            }
        }
        return malha;
    }

    private static int ponto(int i, int j, int nLon, int nLat) {
        if (i == 0) return 0;
        if (i == nLat) return 1;
        return 2 + (i - 1) * nLon + (j % nLon);
    }
}
