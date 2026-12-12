package loginsystem.auth;

import loginsystem.database.BancoDados;
import loginsystem.model.Usuario;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/** Testes de integração do cadastro e do login usando o H2 incluído no JAR. */
class CadastroBancoIntegradoTest {

    @BeforeAll
    static void configurarBancoDeTeste() {
        System.setProperty(
                "horizon.database.url",
                "jdbc:h2:mem:horizon_ci;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000");
    }

    @BeforeEach
    void limparRegistros() throws Exception {
        try (Connection conexao = BancoDados.conectar();
             Statement comando = conexao.createStatement()) {
            comando.executeUpdate("DELETE FROM usuarios");
            comando.executeUpdate("DELETE FROM contatos");
        }
    }

    @Test
    void cadastroPersisteEPermiteLogin() throws Exception {
        Autenticacao.cadastrar(
                "professor_teste",
                "professor@horizon.test",
                "SenhaForte123!",
                "SenhaForte123!");

        Usuario usuario = Autenticacao.autenticar(
                "professor_teste",
                "SenhaForte123!");

        assertNotNull(usuario);
        assertEquals("professor_teste", usuario.getUsuario());
        assertEquals("professor@horizon.test", usuario.getEmail());
        assertNotNull(usuario.getSenhaHash());
    }

    @Test
    void cadastroRejeitaUsuarioDuplicadoSemErroSqlBruto() throws Exception {
        Autenticacao.cadastrar(
                "aluno_teste",
                "aluno@horizon.test",
                "SenhaForte123!",
                "SenhaForte123!");

        CadastroException erro = assertThrows(
                CadastroException.class,
                () -> Autenticacao.cadastrar(
                        "aluno_teste",
                        "outro@horizon.test",
                        "SenhaForte123!",
                        "SenhaForte123!"));

        assertTrue(erro.getMessage().toLowerCase().contains("usuário"));
    }
}
