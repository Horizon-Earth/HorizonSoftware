package loginsystem.database;

import loginsystem.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/** DAO da tabela usuarios. Todo o SQL fica aqui, sempre com PreparedStatement. */
public class UsuarioDAO {

    private static final String SQL_EXISTE_USUARIO =
            "SELECT 1 FROM usuarios WHERE usuario = ? LIMIT 1";
    private static final String SQL_EXISTE_EMAIL =
            "SELECT 1 FROM usuarios WHERE email = ? LIMIT 1";
    private static final String SQL_BUSCAR_BASE =
            "SELECT id, usuario, email, senha_hash, criado_em, ultimo_acesso "
            + "FROM usuarios";
    private static final String SQL_BUSCAR_USUARIO =
            SQL_BUSCAR_BASE + " WHERE usuario = ?";
    private static final String SQL_BUSCAR_EMAIL =
            SQL_BUSCAR_BASE + " WHERE email = ?";
    private static final String SQL_BUSCAR_GOOGLE_ID =
            SQL_BUSCAR_BASE + " WHERE google_id = ?";
    private static final String SQL_INSERIR =
            "INSERT INTO usuarios (usuario, email, senha_hash) VALUES (?, ?, ?)";
    private static final String SQL_INSERIR_GOOGLE =
            "INSERT INTO usuarios (usuario, email, senha_hash, provedor, google_id, foto_url) "
            + "VALUES (?, ?, NULL, 'google', ?, ?)";
    private static final String SQL_ULTIMO_ACESSO =
            "UPDATE usuarios SET ultimo_acesso = CURRENT_TIMESTAMP WHERE id = ?";
    private static final String SQL_TEM_SENHA =
            "SELECT 1 FROM usuarios WHERE id = ? AND senha_hash IS NOT NULL";

    public boolean existeUsuario(String usuario) throws SQLException {
        return existe(SQL_EXISTE_USUARIO, usuario);
    }

    public boolean existeEmail(String email) throws SQLException {
        return existe(SQL_EXISTE_EMAIL, email);
    }

    public Usuario buscarPorUsuario(String usuario) throws SQLException {
        return buscar(SQL_BUSCAR_USUARIO, usuario);
    }

    public Usuario buscarPorEmail(String email) throws SQLException {
        return buscar(SQL_BUSCAR_EMAIL, email);
    }

    public Usuario buscarPorGoogleId(String googleId) throws SQLException {
        return buscar(SQL_BUSCAR_GOOGLE_ID, googleId);
    }

    public Usuario inserirGoogle(String usuario, String email, String googleId, String fotoUrl)
            throws SQLException {
        try (Connection conexao = ConexaoBD.obter();
             PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR_GOOGLE)) {
            comando.setString(1, usuario);
            comando.setString(2, email);
            comando.setString(3, googleId);
            comando.setString(4, fotoUrl);
            comando.executeUpdate();
        }
        return buscarPorGoogleId(googleId);
    }

    public void inserir(String usuario, String email, String senhaHash) throws SQLException {
        try (Connection conexao = ConexaoBD.obter();
             PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR)) {
            comando.setString(1, usuario);
            comando.setString(2, email);
            comando.setString(3, senhaHash);
            comando.executeUpdate();
        }
    }

    public boolean temSenha(int id) throws SQLException {
        try (Connection conexao = ConexaoBD.obter();
             PreparedStatement comando = conexao.prepareStatement(SQL_TEM_SENHA)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public void atualizarUltimoAcesso(int id) throws SQLException {
        try (Connection conexao = ConexaoBD.obter();
             PreparedStatement comando = conexao.prepareStatement(SQL_ULTIMO_ACESSO)) {
            comando.setInt(1, id);
            comando.executeUpdate();
        }
    }

    private Usuario buscar(String sql, String valor) throws SQLException {
        try (Connection conexao = ConexaoBD.obter();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, valor);
            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }

                Timestamp ultimoAcesso = resultado.getTimestamp("ultimo_acesso");
                Timestamp criadoEm = resultado.getTimestamp("criado_em");

                return new Usuario(
                        resultado.getInt("id"),
                        resultado.getString("usuario"),
                        resultado.getString("email"),
                        resultado.getString("senha_hash"),
                        criadoEm == null ? null : criadoEm.toLocalDateTime(),
                        ultimoAcesso == null ? null : ultimoAcesso.toLocalDateTime());
            }
        }
    }

    private boolean existe(String sql, String valor) throws SQLException {
        try (Connection conexao = ConexaoBD.obter();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, valor);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        }
    }
}
