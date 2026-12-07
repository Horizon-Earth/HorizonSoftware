package br.edu.principal.modelo;

/** Tipos de desastre natural, cada um com seu nome e sua cor nos marcadores. */
public enum TipoDesastre {
    TERREMOTO("Terremoto", "#ff6b4a"),
    TEMPESTADE("Tempestade", "#6fa8ff"),
    INCENDIO("Incêndio", "#ffb547"),
    VULCAO("Vulcão", "#d97aff"),
    ENCHENTE("Enchente", "#4fd1c5"),
    SECA("Seca", "#c9a66b"),
    OUTRO("Outro", "#9fb0cf");

    private final String rotulo;
    private final String cor;

    TipoDesastre(String rotulo, String cor) {
        this.rotulo = rotulo;
        this.cor = cor;
    }

    public String rotulo() {
        return rotulo;
    }

    public String cor() {
        return cor;
    }
}
