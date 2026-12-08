package br.edu.ifto.web.dao;

import br.edu.ifto.web.config.ConnectionFactory;
import br.edu.ifto.web.model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {
    public List<Produto> listarTodos() throws SQLException {
        String sql = "SELECT id, nome, descricao, preco, icone, ativo FROM produto WHERE ativo = TRUE ORDER BY id";
        List<Produto> produtos = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) produtos.add(mapear(rs));
        }
        return produtos;
    }

    public Produto buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, descricao, preco, icone, ativo FROM produto WHERE id = ? AND ativo = TRUE";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(rs.getInt("id"), rs.getString("nome"), rs.getString("descricao"),
                rs.getBigDecimal("preco"), rs.getString("icone"), rs.getBoolean("ativo"));
    }
}
