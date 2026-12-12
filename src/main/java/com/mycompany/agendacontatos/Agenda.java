package com.mycompany.agendacontatos;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Agenda {

    private final ContatoDAO contatoDAO;

    public Agenda() {
        this(new ContatoDAO());
    }

    Agenda(ContatoDAO contatoDAO) {
        this.contatoDAO = Objects.requireNonNull(contatoDAO);
    }

    public void adicionarContato(Contato contato) throws SQLException {
        if (contato == null) {
            throw new IllegalArgumentException("O contato não pode ser nulo.");
        }

        validarDados(contato.getNome(), contato.getTelefone());

        contato.setNome(contato.getNome().trim());
        contato.setTelefone(contato.getTelefone().trim());
        contato.setEmail(normalizarEmail(contato.getEmail()));

        contatoDAO.salvar(contato);
    }

    public List<Contato> listarContatos() throws SQLException {
        return new ArrayList<>(contatoDAO.listar());
    }

    public boolean removerContato(Contato contato) throws SQLException {
        if (contato == null) {
            return false;
        }

        return contatoDAO.remover(contato);
    }

    public List<Contato> buscarContatos(String texto) throws SQLException {
        if (texto == null) {
            throw new IllegalArgumentException("Informe o texto da busca.");
        }

        return new ArrayList<>(contatoDAO.buscarPorNome(texto));
    }

    public void editarContato(
            Contato contato,
            String nome,
            String telefone,
            String email) throws SQLException {

        if (contato == null) {
            throw new IllegalArgumentException("O contato não pode ser nulo.");
        }

        validarDados(nome, telefone);

        String nomeAnterior = contato.getNome();
        String telefoneAnterior = contato.getTelefone();
        String emailAnterior = contato.getEmail();

        contato.setNome(nome.trim());
        contato.setTelefone(telefone.trim());
        contato.setEmail(normalizarEmail(email));

        try {
            contatoDAO.editar(contato);
        } catch (SQLException erro) {
            contato.setNome(nomeAnterior);
            contato.setTelefone(telefoneAnterior);
            contato.setEmail(emailAnterior);
            throw erro;
        }
    }

    private void validarDados(String nome, String telefone) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }

        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("O telefone é obrigatório.");
        }
    }

    private String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }

        return email.trim();
    }
}
