package br.edu.principal;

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

            verificarRecurso("/style.css");
            verificarRecurso("/icons/globo.png");
            verificarRecurso("/images/logo.png");
            verificarRecurso("/com/mycompany/agendacontatos/primary.fxml");
            verificarRecurso("/com/mycompany/agendacontatos/estilo.css");
            verificarRecurso("/com/mycompany/agendacontatos/images/fundo.png");
            verificarRecurso("/database/login/schema.sql");
            verificarRecurso("/database/agenda/schema.sql");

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
}
