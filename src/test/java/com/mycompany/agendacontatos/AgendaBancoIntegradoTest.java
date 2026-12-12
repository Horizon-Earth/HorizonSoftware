package com.mycompany.agendacontatos;

import loginsystem.database.BancoDados;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Exercita o CRUD real da Agenda no H2 empacotado com o aplicativo. */
class AgendaBancoIntegradoTest {

    @BeforeAll
    static void configurarBancoDeTeste() {
        System.setProperty(
                "horizon.database.url",
                "jdbc:h2:mem:horizon_ci;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000");
    }

    @BeforeEach
    void limparContatos() throws Exception {
        try (Connection conexao = BancoDados.conectar();
             Statement comando = conexao.createStatement()) {
            comando.executeUpdate("DELETE FROM contatos");
        }
    }

    @Test
    void executaCadastroBuscaEdicaoEExclusao() throws Exception {
        ContatoDAO dao = new ContatoDAO();
        Contato contato = new Contato("Maria Silva", "85999990000", "maria@exemplo.test");

        dao.salvar(contato);
        assertTrue(contato.getId() > 0, "O banco deve devolver o ID gerado.");

        List<Contato> encontrados = dao.buscarPorNome("maria");
        assertEquals(1, encontrados.size());
        assertEquals(contato.getId(), encontrados.get(0).getId());

        contato.setNome("Maria Souza");
        contato.setTelefone("85988887777");
        dao.editar(contato);

        Contato atualizado = dao.listar().get(0);
        assertEquals("Maria Souza", atualizado.getNome());
        assertEquals("85988887777", atualizado.getTelefone());

        assertTrue(dao.remover(contato));
        assertTrue(dao.listar().isEmpty());
        assertFalse(dao.remover(contato));
    }
}
