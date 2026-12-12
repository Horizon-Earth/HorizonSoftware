package loginsystem.ui;

import java.util.function.Consumer;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import loginsystem.auth.Autenticacao;
import loginsystem.auth.AutenticacaoGoogle;
import loginsystem.auth.DadosGoogle;
import loginsystem.model.Sessao;
import loginsystem.model.Usuario;
import loginsystem.util.Alertas;
import loginsystem.util.Recursos;

/**
 * Tela de login do Horizon Earth.
 * Só entra quem já está cadastrado no banco; quem não tem conta
 * usa o link "Cadastre-se" (TelaCadastro).
 */
public class TelaLogin {

    private final Stage palco;
    private final Consumer<Usuario> aoEntrar;

    public TelaLogin(Stage palco) {
        this(palco, null);
    }

    /** Permite que o aplicativo integrado controle a navegação após a autenticação. */
    public TelaLogin(Stage palco, Consumer<Usuario> aoEntrar) {
        this.palco = palco;
        this.aoEntrar = aoEntrar;
    }

    public void mostrar() {

        Label titulo = new Label("Horizon");
        titulo.getStyleClass().add("titulo-card");

        Label subtitulo = new Label("Entre para acessar o aplicativo");
        subtitulo.getStyleClass().add("subtitulo-login");

        // ----- Usuário -----
        Label labelUsuario = new Label("Usuário");
        labelUsuario.getStyleClass().add("label-card");

        TextField campoUsuario = new TextField();
        campoUsuario.setPromptText("Seu usuário");
        campoUsuario.getStyleClass().addAll("campo-card", "campo-com-icone");
        ImageView iconeUsuario = Recursos.criarIcone(PainelMarca.CAMINHO_ICONES + "pessoa.png", 18, 18);
        iconeUsuario.setMouseTransparent(true);
        StackPane caixaUsuario = new StackPane(campoUsuario, iconeUsuario);
        StackPane.setAlignment(iconeUsuario, Pos.CENTER_LEFT);
        StackPane.setMargin(iconeUsuario, new Insets(0, 0, 0, 16));

        // ----- Senha (com olho) -----
        Label labelSenha = new Label("Senha");
        labelSenha.getStyleClass().add("label-card");

        CampoSenha campoSenha = new CampoSenha("Sua senha");

        // ----- Botão Entrar -----
        Button botaoEntrar = new Button("Entrar");
        botaoEntrar.setMaxWidth(Double.MAX_VALUE);
        botaoEntrar.setPrefHeight(48);
        botaoEntrar.getStyleClass().add("botao-principal");
        botaoEntrar.setOnAction(e -> {
            String usuario = campoUsuario.getText().trim();
            String senha = campoSenha.getTexto();

            if (usuario.isEmpty() || senha.isEmpty()) {
                Alertas.mostrarErro("Campos vazios", "Preencha usuário e senha.");
                return;
            }

            // Consulta ao banco e hash rodam em segundo plano (a janela não trava)
            botaoEntrar.setDisable(true);
            botaoEntrar.setText("Entrando...");

            Task<Usuario> tarefa = new Task<>() {
                @Override
                protected Usuario call() throws Exception {
                    return Autenticacao.autenticar(usuario, senha);
                }
            };

            tarefa.setOnSucceeded(ev -> {
                Usuario logado = tarefa.getValue();
                if (logado != null) {
                    // Login ok: cria a sessão (horário capturado aqui) e abre o painel
                    if (aoEntrar != null) {
                        aoEntrar.accept(logado);
                    } else {
                        Sessao sessao = new Sessao(logado.getUsuario());
                        new PainelPrincipal(sessao).mostrar(new Stage());
                        palco.close();
                    }
                } else {
                    botaoEntrar.setDisable(false);
                    botaoEntrar.setText("Entrar");
                    // Mensagem genérica: não revela se foi o usuário ou a senha
                    Alertas.mostrarErro("Falha no login", "Usuário ou senha incorretos.");
                    campoSenha.limpar();
                    campoSenha.focar();
                }
            });

            tarefa.setOnFailed(ev -> {
                botaoEntrar.setDisable(false);
                botaoEntrar.setText("Entrar");
                Throwable erro = tarefa.getException();
                if (erro != null) {
                    erro.printStackTrace();
                }
                Alertas.mostrarErroBanco();
            });

            Thread thread = new Thread(tarefa);
            thread.setDaemon(true);
            thread.start();
        });

        // Enter no usuário vai para a senha; Enter na senha faz o login
        campoUsuario.setOnAction(e -> campoSenha.focar());
        campoSenha.aoConfirmar(botaoEntrar::fire);

        Hyperlink linkCadastro = new Hyperlink("Criar conta");
        linkCadastro.getStyleClass().add("link-card");
        linkCadastro.setOnAction(e -> new TelaCadastro(palco, aoEntrar).mostrar());

        Label textoConta = new Label("Ainda não tem uma conta?");
        textoConta.getStyleClass().add("texto-card");

        Button botaoGoogle = new Button("Entrar com Google");
        botaoGoogle.setPrefHeight(42);
        botaoGoogle.getStyleClass().add("botao-social");
        botaoGoogle.setMaxWidth(Double.MAX_VALUE);
        botaoGoogle.setOnAction(e -> entrarComGoogle(botaoGoogle));

        HBox linhaCadastro = new HBox(5, textoConta, linkCadastro);
        linhaCadastro.setAlignment(Pos.CENTER_LEFT);

        // ==================== MONTAGEM DO PAINEL ====================
        VBox formulario = new VBox(14,
            titulo, subtitulo,
            new VBox(7, labelUsuario, caixaUsuario),
            new VBox(7, labelSenha, campoSenha),
            botaoEntrar,
            botaoGoogle,
            linhaCadastro
        );
        formulario.setSpacing(20);
        formulario.setAlignment(Pos.CENTER_LEFT);
        formulario.setPadding(new Insets(48, 72, 48, 72));
        formulario.setPrefWidth(600);
        formulario.getStyleClass().add("painel-formulario");

        Scene cena = PainelMarca.criarCena(formulario);
        PainelMarca.exibir(palco, cena);
    }

    /** Login ou cadastro com a conta do Google (em segundo plano, sem travar a janela). */
    private void entrarComGoogle(Button botaoGoogle) {

        if (!AutenticacaoGoogle.temCredenciaisConfiguradas()) {
            Alertas.mostrarErro("Login com o Google",
                    "Configure google.client.id e google.client.secret em "
                    + "resources/google.properties e tente novamente.\n"
                    + "O login de demonstração foi removido porque aceitava qualquer e-mail sem "
                    + "validar a conta com o Google.");
            return;
        }

        botaoGoogle.setDisable(true);
        botaoGoogle.setText("Entrando com o Google...");

        Task<Usuario> tarefa = new Task<>() {
            @Override
            protected Usuario call() throws Exception {
                DadosGoogle dados = AutenticacaoGoogle.autenticar();
                if (dados == null) {
                    return null; // o usuário cancelou
                }
                return Autenticacao.entrarComGoogle(dados);
            }
        };

        tarefa.setOnSucceeded(ev -> {
            Usuario logado = tarefa.getValue();
            botaoGoogle.setDisable(false);
            botaoGoogle.setText("Google");
            if (logado != null) {
                if (aoEntrar != null) {
                    aoEntrar.accept(logado);
                } else {
                    Sessao sessao = new Sessao(logado.getUsuario());
                    new PainelPrincipal(sessao).mostrar(new Stage());
                    palco.close();
                }
            }
        });

        tarefa.setOnFailed(ev -> {
            botaoGoogle.setDisable(false);
            botaoGoogle.setText("Google");
            Throwable erro = tarefa.getException();
            String mensagem = erro != null && erro.getMessage() != null
                    ? erro.getMessage() : "Falha inesperada.";
            Alertas.mostrarErro("Login com o Google", mensagem);
        });

        Thread thread = new Thread(tarefa);
        thread.setDaemon(true);
        thread.start();
    }
}
