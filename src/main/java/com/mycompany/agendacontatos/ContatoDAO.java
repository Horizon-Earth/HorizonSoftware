package com.mycompany.agendacontatos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ContatoDAO {

    public void salvar(Contato contato) throws SQLException {
        if (contato == null) {
            throw new IllegalArgumentException("O contato não pode ser nulo.");
        }

        String sql = """
                INSERT INTO contatos (nome, telefone, email)
                VALUES (?, ?, ?)
                """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, contato.getNome());
            comando.setString(2, contato.getTelefone());
            comando.setString(3, contato.getEmail());

            if (comando.executeUpdate() == 0) {
                throw new SQLException("Não foi possível cadastrar o contato.");
            }

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (!chaves.next()) {
                    throw new SQLException("O banco não retornou o ID do contato cadastrado.");
                }

                contato.setId(chaves.getInt(1));
            }
        }
    }

    public List<Contato> listar() throws SQLException {
        String sql = """
                SELECT id, nome, telefone, email
                FROM contatos
                ORDER BY nome ASC, id ASC
                """;

        List<Contato> contatos = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                contatos.add(mapearContato(resultado));
            }
        }

        return contatos;
    }

    public List<Contato> buscarPorNome(String texto) throws SQLException {
        if (texto == null) {
            throw new IllegalArgumentException("Informe o texto da busca.");
        }

        String busca = texto.trim().toLowerCase(Locale.ROOT);
        if (busca.isEmpty()) {
            return listar();
        }

        String sql = """
                SELECT id, nome, telefone, email
                FROM contatos
                WHERE LOWER(nome) LIKE ?
                ORDER BY nome ASC, id ASC
                """;

        List<Contato> contatos = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, "%" + busca + "%");

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    contatos.add(mapearContato(resultado));
                }
            }
        }

        return contatos;
    }

    public void editar(Contato contato) throws SQLException {
        if (contato == null) {
            throw new IllegalArgumentException("O contato não pode ser nulo.");
        }
        if (contato.getId() <= 0) {
            throw new IllegalArgumentException("O contato precisa ter um ID válido para ser editado.");
        }

        String sql = """
                UPDATE contatos
                SET nome = ?, telefone = ?, email = ?
                WHERE id = ?
                """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, contato.getNome());
            comando.setString(2, contato.getTelefone());
            comando.setString(3, contato.getEmail());
            comando.setInt(4, contato.getId());

            int registrosAlterados = comando.executeUpdate();
            if (registrosAlterados == 0) {
                try (PreparedStatement verificacao =
                             conexao.prepareStatement("SELECT 1 FROM contatos WHERE id = ?")) {
                    verificacao.setInt(1, contato.getId());
                    try (ResultSet resultado = verificacao.executeQuery()) {
                        if (!resultado.next()) {
                            throw new SQLException(
                                    "O contato informado não existe mais no banco de dados.");
                        }
                    }
                }
            }
        }
    }

    public boolean remover(Contato contato) throws SQLException {
        if (contato == null || contato.getId() <= 0) {
            return false;
        }

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                     conexao.prepareStatement("DELETE FROM contatos WHERE id = ?")) {

            comando.setInt(1, contato.getId());
            return comando.executeUpdate() > 0;
        }
    }

    protected Contato mapearContato(ResultSet resultado) throws SQLException {
        Contato contato = new Contato(
                resultado.getString("nome"),
                resultado.getString("telefone"),
                resultado.getString("email"));

        contato.setId(resultado.getInt("id"));
        return contato;
    }
}
