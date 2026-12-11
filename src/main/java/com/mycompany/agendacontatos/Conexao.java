package com.mycompany.agendacontatos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Conexão da Agenda. Mantém configuração separada do banco de autenticação. */
public class Conexao {

    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/agenda_contatos";

    private Conexao() {
    }

    public static Connection conectar() throws SQLException {
        String url = variavel("AGENDA_DB_URL", URL_PADRAO);
        String usuario = variavel("AGENDA_DB_USER", "root");
        String senha = variavel("AGENDA_DB_PASSWORD",
                variavel("DB_SENHA", ""));
        return DriverManager.getConnection(url, usuario, senha);
    }

    private static String variavel(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? padrao : valor;
    }
}
