package br.edu.principal.globo;

/**
 * Contas para desenhar coisas 2D (marcadores, halo) exatamente sobre o planeta 3D.
 * Reproduz a câmera: ela fica a "distância" do centro, girada por yaw (em Y) e pitch (em X),
 * olhando para o centro, com campo de visão vertical de 30° (o padrão do JavaFX).
 */
public final class ProjecaoGlobo {

    /** Campo de visão vertical da câmera, em graus. Se os desenhos 2D ficarem deslocados do planeta, ajuste aqui. */
    public static final double CAMPO_DE_VISAO_GRAUS = 30;

    /** Onde um ponto do planeta aparece na tela. "frente" vale 1 de frente para a câmera e 0 na borda. */
    public record Ponto(double x, double y, boolean visivel, double frente) {
    }

    private ProjecaoGlobo() {
    }

    public static Ponto projetar(double latitude, double longitude, double raio,
                                 double yaw, double pitch, double distancia, double largura, double altura) {
        double lat = Math.toRadians(latitude);
        double lon = Math.toRadians(longitude);
        // ponto no planeta (mesma correspondência da esfera: norte = -Y, longitude 0 em -Z, leste = +X)
        double px = raio * Math.cos(lat) * Math.sin(lon);
        double py = -raio * Math.sin(lat);
        double pz = -raio * Math.cos(lat) * Math.cos(lon);

        // eixos da câmera no mundo: M = Ry(yaw) · Rx(pitch)
        double[] direita = girar(1, 0, 0, yaw, pitch);
        double[] baixo = girar(0, 1, 0, yaw, pitch);
        double[] frente = girar(0, 0, 1, yaw, pitch);
        double[] cam = girar(0, 0, -distancia, yaw, pitch);

        double vx = px - cam[0];
        double vy = py - cam[1];
        double vz = pz - cam[2];
        double zc = vx * frente[0] + vy * frente[1] + vz * frente[2];
        double xc = vx * direita[0] + vy * direita[1] + vz * direita[2];
        double yc = vx * baixo[0] + vy * baixo[1] + vz * baixo[2];

        double foco = (altura / 2) / Math.tan(Math.toRadians(CAMPO_DE_VISAO_GRAUS / 2));
        double sx = largura / 2 + foco * xc / zc;
        double sy = altura / 2 + foco * yc / zc;

        // o ponto está do lado que a câmera enxerga? (plano tangente: P·C > R²)
        double doLadoDeCa = px * cam[0] + py * cam[1] + pz * cam[2];
        boolean visivel = zc > 0 && doLadoDeCa > raio * raio;

        // cosseno entre a normal do ponto e a direção até a câmera (1 = de frente, 0 = na borda)
        double nx = px / raio, ny = py / raio, nz = pz / raio;
        double dx = cam[0] - px, dy = cam[1] - py, dz = cam[2] - pz;
        double tamanho = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double cosseno = (nx * dx + ny * dy + nz * dz) / tamanho;
        return new Ponto(sx, sy, visivel, Math.max(0, cosseno));
    }

    /** Raio, em pixels, do contorno do planeta na tela. */
    public static double raioDoLimbo(double raio, double distancia, double altura) {
        double foco = (altura / 2) / Math.tan(Math.toRadians(CAMPO_DE_VISAO_GRAUS / 2));
        return foco * raio / Math.sqrt(distancia * distancia - raio * raio);
    }

    /** Aplica Rx(pitch) e depois Ry(yaw), como as transformações da câmera do JavaFX. */
    private static double[] girar(double x, double y, double z, double yaw, double pitch) {
        double p = Math.toRadians(pitch);
        double y1 = y * Math.cos(p) - z * Math.sin(p);
        double z1 = y * Math.sin(p) + z * Math.cos(p);
        double w = Math.toRadians(yaw);
        double x2 = x * Math.cos(w) + z1 * Math.sin(w);
        double z2 = -x * Math.sin(w) + z1 * Math.cos(w);
        return new double[]{x2, y1, z2};
    }
}
