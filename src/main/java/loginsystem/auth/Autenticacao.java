package loginsystem.auth;

import loginsystem.database.UsuarioDAO;
import loginsystem.model.Usuario;
import loginsystem.util.Senhas;
import loginsystem.util.Validador;

import java.sql.SQLException;

/**
 * Lógica de autenticação e cadastro.
 * O acesso ao banco ocorre fora da thread da interface.
 */
public class Autenticacao {

    private static final UsuarioDAO DAO = new UsuarioDAO();

    private Autenticacao() {
    }

    public static Usuario autenticar(String usuario, String senha) throws SQLException {
        Usuario encontrado = DAO.buscarPorUsuario(usuario);

        if (encontrado == null) {
            Senhas.simularVerificacao(senha);
            return null;
        }
        if (!Senhas.verificar(senha, encontrado.getSenhaHash())) {
            return null;
        }

        DAO.atualizarUltimoAcesso(encontrado.getId());
        return encontrado;
    }

    public static void cadastrar(String usuario, String email, String senha, String confirmacao)
            throws CadastroException, SQLException {

        usuario = usuario == null ? "" : usuario.trim();
        email = email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);

        String erro = Validador.validarUsuario(usuario);
        if (erro == null) erro = Validador.validarEmail(email);
        if (erro == null) erro = Validador.validarSenha(senha);
        if (erro != null) {
            throw new CadastroException(erro);
        }
        if (!senha.equals(confirmacao)) {
            throw new CadastroException("As senhas não coincidem.");
        }

        if (DAO.existeUsuario(usuario)) {
            throw new CadastroException("Este nome de usuário já está em uso.");
        }
        if (DAO.existeEmail(email)) {
            throw new CadastroException("Este e-mail já está cadastrado.");
        }

        try {
            DAO.inserir(usuario, email, Senhas.gerarHash(senha));
        } catch (SQLException e) {
            if (violacaoDeIntegridade(e)) {
                throw new CadastroException("Usuário ou e-mail já cadastrado.");
            }
            throw e;
        }
    }

    public static Usuario entrarComGoogle(DadosGoogle dados) throws Exception {
        if (dados == null || dados.email == null || dados.email.isBlank()) {
            return null;
        }

        String email = dados.email.trim().toLowerCase(java.util.Locale.ROOT);

        Usuario peloGoogle = DAO.buscarPorGoogleId(dados.id);
        if (peloGoogle != null) {
            DAO.atualizarUltimoAcesso(peloGoogle.getId());
            return peloGoogle;
        }

        Usuario peloEmail = DAO.buscarPorEmail(email);
        if (peloEmail != null && DAO.temSenha(peloEmail.getId())) {
            throw new Exception("Este e-mail já está cadastrado com senha. "
                    + "Entre com usuário e senha na tela de login.");
        }

        String usuario = novoNomeDeUsuario(email);
        return DAO.inserirGoogle(usuario, email, dados.id, dados.fotoUrl);
    }

    private static String novoNomeDeUsuario(String email) throws SQLException {
        String base = (email.indexOf('@') > 0 ? email.substring(0, email.indexOf('@')) : "usuario")
                .toLowerCase(java.util.Locale.ROOT)
                .replaceAll("[^a-z0-9._]", "_")
                .replaceAll("^[._]+|[._]+$", "");
        if (base.length() < 3) {
            base = "google" + base;
        }
        if (base.length() > 30) {
            base = base.substring(0, 30);
        }
        base = base.replaceAll("[._]+$", "");
        if (base.length() < 3) {
            base = "usuario";
        }

        String candidato = base;
        int sufixo = 1;
        while (DAO.existeUsuario(candidato)) {
            String textoSufixo = String.valueOf(sufixo++);
            int limite = 30 - textoSufixo.length();
            candidato = (limite > 0 ? base.substring(0, Math.min(base.length(), limite)) : "")
                    + textoSufixo;
        }
        return candidato;
    }

    private static boolean violacaoDeIntegridade(SQLException erro) {
        for (SQLException atual = erro; atual != null; atual = atual.getNextException()) {
            String estado = atual.getSQLState();
            if ((estado != null && estado.startsWith("23"))
                    || atual.getErrorCode() == 1062
                    || atual.getErrorCode() == 23505) {
                return true;
            }
        }
        return false;
    }
}
