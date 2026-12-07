package br.edu.principal.modelo;

import java.util.List;

/** O que a busca devolve: as cidades encontradas, ou um aviso de como digitar quando não há nada para mostrar. */
public record ResultadoBusca(List<Local> lugares, String aviso) {
}
