package br.edu.principal.servico;

import br.edu.principal.modelo.Local;
import java.util.List;

/** Cidades sugeridas quando a caixa de busca está vazia, para dar um ponto de partida (como nos apps de clima). */
public final class CidadesPopulares {

    public static final List<Local> LISTA = List.of(
            new Local("São Paulo", "São Paulo", "Brasil", -23.5475, -46.63611),
            new Local("Rio de Janeiro", "Rio de Janeiro", "Brasil", -22.90642, -43.18223),
            new Local("Brasília", "Distrito Federal", "Brasil", -15.77972, -47.92972),
            new Local("Lisboa", "Lisboa", "Portugal", 38.71667, -9.13333),
            new Local("Nova York", "Nova York", "Estados Unidos", 40.71427, -74.00597),
            new Local("Londres", "Inglaterra", "Reino Unido", 51.50853, -0.12574),
            new Local("Tóquio", "Tóquio", "Japão", 35.6895, 139.69171),
            new Local("Paris", "Île-de-France", "França", 48.85341, 2.3488));

    private CidadesPopulares() {
    }
}
