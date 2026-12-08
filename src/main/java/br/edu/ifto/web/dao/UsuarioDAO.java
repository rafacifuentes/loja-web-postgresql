package br.edu.ifto.web.dao;

import br.edu.ifto.web.config.ConnectionFactory;
import br.edu.ifto.web.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {
    /** Retorna apenas dados seguros do usuário; a senha nunca vai para a HttpSession. */
    public Usuario autenticar(String email, String senha) throws SQLException {
        if (email == null || senha == null || email.isBlank() || senha.isBlank()) return null;

        String sql = "SELECT id, nome, email FROM usuario "
                + "WHERE LOWER(email) = LOWER(?) AND senha = ? AND ativo = TRUE";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            statement.setString(2, senha);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getLong("id"), rs.getString("nome"), rs.getString("email"));
                }
            }
        }
        return null;
    }
}
