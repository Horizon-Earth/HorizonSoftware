package br.edu.principal.globo;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.transform.Rotate;

/**
 * O planeta Terra, as nuvens e o céu estrelado. O planeta fica parado no centro da cena;
 * quem se move é a câmera. As nuvens giram bem devagar por cima, e o céu fica em volta de tudo.
 * Todas as esferas usam EsferaTerra, com o mapa colado sem distorção.
 */
public class Planeta extends Group {

    public static final double RAIO = 200;

    private static final double GRAUS_DAS_NUVENS_POR_SEGUNDO = 0.35;

    private final Rotate giroDasNuvens = new Rotate(0, Rotate.Y_AXIS);
    private double anguloDasNuvens;

    public Planeta() {
        getChildren().addAll(criarCeu(), criarTerra());
        Node nuvens = criarNuvens();
        if (nuvens != null) {
            getChildren().add(nuvens); // depois da Terra, porque é translúcida
        }
    }

    /** Roda a cada quadro: as nuvens andam devagar. */
    public void atualizar(double dt) {
        anguloDasNuvens += GRAUS_DAS_NUVENS_POR_SEGUNDO * dt;
        giroDasNuvens.setAngle(anguloDasNuvens);
    }

    private MeshView criarTerra() {
        MeshView terra = EsferaTerra.criar(RAIO, 192, 96);
        PhongMaterial material = new PhongMaterial();

        Image textura = carregar("/images/earth_texture.jpg");
        if (textura != null) {
            material.setDiffuseMap(textura);
        } else {
            material.setDiffuseColor(Color.rgb(40, 90, 160));
        }

        // Brilho só no oceano: o mapa especular é branco na água e preto na terra
        Image especular = carregar("/images/earth_specular.png");
        if (especular != null) {
            material.setSpecularMap(especular);
            material.setSpecularColor(Color.WHITE);
            material.setSpecularPower(40);
        }
        terra.setMaterial(material);
        return terra;
    }

    /** Casca translúcida um pouco maior que o planeta, com a imagem das nuvens. Sem a imagem, não há nuvens. */
    private Node criarNuvens() {
        Image imagem = carregar("/images/clouds.png");
        if (imagem == null) {
            return null;
        }
        MeshView nuvens = EsferaTerra.criar(RAIO * 1.012, 128, 64);
        PhongMaterial material = new PhongMaterial(Color.WHITE);
        material.setDiffuseMap(imagem);
        nuvens.setMaterial(material);
        nuvens.getTransforms().add(giroDasNuvens);
        return nuvens;
    }

    /** Esfera enorme em volta de tudo, com o céu estrelado por dentro. */
    private MeshView criarCeu() {
        MeshView cupula = EsferaTerra.criar(4000, 96, 48);
        cupula.setCullFace(CullFace.FRONT);
        PhongMaterial material = new PhongMaterial(Color.BLACK);
        Image estrelas = carregar("/images/stars.jpg");
        if (estrelas != null) {
            material.setSelfIlluminationMap(estrelas);
        }
        cupula.setMaterial(material);
        return cupula;
    }

    private Image carregar(String caminho) {
        try {
            var fluxo = getClass().getResourceAsStream(caminho);
            if (fluxo == null) {
                System.out.println("Aviso: imagem não encontrada em " + caminho + " -- usando visual simples no lugar.");
                return null;
            }
            return new Image(fluxo);
        } catch (Exception e) {
            System.out.println("Erro ao carregar " + caminho + ": " + e.getMessage());
            return null;
        }
    }
}
