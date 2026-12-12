package loginsystem.database;

import java.sql.Connection;
import java.sql.SQLException;

/** Compatibilidade do LoginSystem com o banco local embutido do aplicativo. */
public final class ConexaoBD {

    private ConexaoBD() {
    }

    /** Abre uma conexão e cria as tabelas automaticamente no primeiro uso. */
    public static Connection obter() throws SQLException {
        return BancoDados.conectar();
    }

    /** Verifica a conexão e prepara a estrutura do banco. */
    public static boolean testar() {
        try (Connection conexao = obter()) {
            return conexao.isValid(3);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
