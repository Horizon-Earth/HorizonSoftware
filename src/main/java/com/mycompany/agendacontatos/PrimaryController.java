package com.mycompany.agendacontatos;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

/** Controlador da interface atualizada da Agenda de Contatos. */
public class PrimaryController {

    private final Agenda agenda;
    private Contato contatoEmEdicao;

    @FXML private TextField campoNome;
    @FXML private TextField campoTelefone;
    @FXML private TextField campoEmail;
    @FXML private TextField campoBusca;
    @FXML private Label mensagem;
    @FXML private Label totalContatos;
    @FXML private Label estadoTabela;
    @FXML private TableView<Contato> tabelaContatos;
    @FXML private TableColumn<Contato, String> colunaNome;
    @FXML private TableColumn<Contato, String> colunaTelefone;
    @FXML private TableColumn<Contato, String> colunaEmail;
    @FXML private Button botaoSalvar;
    @FXML private Button botaoRemover;

    public PrimaryController() {
        this(new Agenda());
    }

    PrimaryController(Agenda agenda) {
        this.agenda = agenda;
    }

    @FXML
    private void initialize() {
        colunaNome.setCellFactory(coluna -> celulaComTextoCompleto());
        colunaTelefone.setCellFactory(coluna -> celulaComTextoCompleto());
        colunaEmail.setCellFactory(coluna -> celulaComTextoCompleto());

        colunaNome.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getNome()));
        colunaTelefone.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getTelefone()));
        colunaEmail.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getEmail()));

        tabelaContatos.getSelectionModel().selectedItemProperty().addListener(
                (obs, antes, contato) -> {
                    contatoEmEdicao = contato;
                    botaoSalvar.setDisable(contato == null);
                    botaoRemover.setDisable(contato == null);

                    if (contato != null) {
                        campoNome.setText(contato.getNome());
                        campoTelefone.setText(contato.getTelefone());
                        campoEmail.setText(contato.getEmail());
                        informar("Contato selecionado. Edite os campos e salve.");
                    }
                });

        campoBusca.textProperty().addListener((obs, antes, agora) -> {
            limparFormulario();
            if (atualizarTabela()) {
                informar("Preencha os campos para cadastrar ou selecione um contato para editar.");
            }
        });

        if (atualizarTabela()) {
            informar("Preencha os campos para cadastrar um contato.");
        }
    }

    @FXML
    private void adicionarContato() {
        if (!validarCampos()) return;

        Contato contato = new Contato(
                campoNome.getText().trim(),
                campoTelefone.getText().trim(),
                campoEmail.getText().trim());

        try {
            agenda.adicionarContato(contato);
            limparFormulario();
            atualizarAposOperacao("Contato adicionado.");
            campoNome.requestFocus();
        } catch (SQLException e) {
            exibirMensagem("Erro ao salvar contato no banco.", "erro");
            e.printStackTrace();
        }
    }

    @FXML
    private void salvarEdicao() {
        if (contatoEmEdicao == null) {
            informar("Selecione um contato na tabela.");
            return;
        }
        if (!validarCampos()) return;

        try {
            agenda.editarContato(
                    contatoEmEdicao,
                    campoNome.getText().trim(),
                    campoTelefone.getText().trim(),
                    campoEmail.getText().trim());

            limparFormulario();
            atualizarAposOperacao("Contato atualizado.");
            tabelaContatos.requestFocus();
        } catch (SQLException e) {
            exibirMensagem("Erro ao atualizar contato no banco.", "erro");
            e.printStackTrace();
        }
    }

    @FXML
    private void removerContato() {
        if (contatoEmEdicao == null) {
            informar("Selecione um contato na tabela.");
            return;
        }

        Contato contato = contatoEmEdicao;
        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Remover " + contato.getNome() + "?",
                ButtonType.YES,
                ButtonType.NO);
        alerta.setTitle("Remover contato");
        alerta.setHeaderText(null);
        alerta.initOwner(tabelaContatos.getScene().getWindow());

        if (alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                agenda.removerContato(contato);
                limparFormulario();
                atualizarAposOperacao("Contato removido.");
                tabelaContatos.requestFocus();
            } catch (SQLException e) {
                exibirMensagem("Erro ao remover contato do banco.", "erro");
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void limparCampos() {
        limparFormulario();
        informar("Pronto para um novo contato.");
        campoNome.requestFocus();
    }

    private void limparFormulario() {
        tabelaContatos.getSelectionModel().clearSelection();
        contatoEmEdicao = null;
        botaoSalvar.setDisable(true);
        botaoRemover.setDisable(true);
        campoNome.clear();
        campoTelefone.clear();
        campoEmail.clear();
    }

    private boolean validarCampos() {
        if (campoNome.getText().isBlank()) {
            exibirMensagem("Informe o nome.", "erro");
            campoNome.requestFocus();
            return false;
        }
        if (campoTelefone.getText().isBlank()) {
            exibirMensagem("Informe o telefone.", "erro");
            campoTelefone.requestFocus();
            return false;
        }
        return true;
    }

    private void informar(String texto) {
        exibirMensagem(texto, null);
    }

    private void exibirMensagem(String texto, String estado) {
        mensagem.getStyleClass().removeAll("erro", "sucesso");
        if (estado != null) mensagem.getStyleClass().add(estado);
        mensagem.setText(texto);
    }

    private TableCell<Contato, String> celulaComTextoCompleto() {
        return new TableCell<>() {
            private final Tooltip completo = new Tooltip();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                String texto = empty ? null : item;
                setText(texto);
                completo.setText(texto);
                setTooltip(texto == null || texto.isBlank() ? null : completo);
                setAccessibleText(texto);
            }
        };
    }

    private void atualizarAposOperacao(String resultado) {
        if (atualizarTabela()) {
            exibirMensagem(resultado, "sucesso");
        } else {
            exibirMensagem(resultado + " Não foi possível recarregar a lista.", "erro");
        }
    }

    private boolean atualizarTabela() {
        try {
            var resultados = agenda.buscarContatos(campoBusca.getText());
            int total = agenda.listarContatos().size();
            tabelaContatos.getItems().setAll(resultados);
            tabelaContatos.refresh();
            totalContatos.setText(resultados.size() + " exibidos / " + total + " cadastrados");
            estadoTabela.setText(total == 0
                    ? "Nenhum contato cadastrado ainda."
                    : "Nenhum contato corresponde à busca.");
            return true;
        } catch (SQLException e) {
            tabelaContatos.getItems().clear();
            estadoTabela.setText("Lista indisponível no momento.");
            totalContatos.setText("Lista indisponível");
            exibirMensagem("Erro ao carregar contatos do banco.", "erro");
            e.printStackTrace();
            return false;
        }
    }
}
