package br.edu.principal;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import loginsystem.database.BancoDados;

/**
 * Ponto de entrada do JAR sombreado.
 * A classe intermediária evita que o launcher do Java tente iniciar
 * diretamente uma subclasse de javafx.application.Application.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && "--smoke-test".equals(args[0])) {
            verificarClasse("javafx.application.Application");
            verificarClasse("br.edu.principal.Main");
            verificarClasse("loginsystem.auth.Autenticacao");
            verificarClasse("loginsystem.auth.AutenticacaoGoogle");
            verificarClasse("com.mycompany.agendacontatos.App");
            verificarClasse("org.h2.Driver");

            verificarRecurso("/style.css");
            verificarRecurso("/icons/globo.png");
            verificarRecurso("/images/logo.png");
            verificarRecurso("/images/painel-espacial.png");
            verificarRecurso("/com/mycompany/agendacontatos/primary.fxml");
            verificarRecurso("/com/mycompany/agendacontatos/estilo.css");
            verificarRecurso("/com/mycompany/agendacontatos/images/fundo.png");
            verificarRecurso("/database/login/schema.sql");
            verificarRecurso("/database/agenda/schema.sql");

            verificarBancoLocal();

            System.out.println("HORIZON_SMOKE_TEST_OK");
            return;
        }
        Main.main(args);
    }

    private static void verificarClasse(String nome) throws ClassNotFoundException {
        Class.forName(nome);
    }

    private static void verificarRecurso(String caminho) {
        if (Launcher.class.getResource(caminho) == null) {
            throw new IllegalStateException("Recurso ausente no JAR: " + caminho);
        }
    }

    /** Exercita a criação real das tabelas usando o banco incluído no JAR. */
    private static void verificarBancoLocal() throws SQLException {
        BancoDados.inicializar();

        try (Connection conexao = BancoDados.conectar();
             Statement comando = conexao.createStatement()) {
            verificarTabela(comando, "SELECT COUNT(*) FROM usuarios");
            verificarTabela(comando, "SELECT COUNT(*) FROM contatos");
        }

        System.out.println("HORIZON_DATABASE_OK");
    }

    private static void verificarTabela(Statement comando, String consulta)
            throws SQLException {
        try (ResultSet resultado = comando.executeQuery(consulta)) {
            if (!resultado.next()) {
                throw new SQLException("Falha ao validar tabela: " + consulta);
            }
        }
    }
}
