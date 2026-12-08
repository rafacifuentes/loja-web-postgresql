package br.edu.ifto.web.dao;

import br.edu.ifto.web.config.ConnectionFactory;
import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.Usuario;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Persiste pedido e itens em uma única transação JDBC. */
public class PedidoDAO {
    public long criarPedido(Usuario usuario, Map<Integer, ItemCarrinho> itensCarrinho) throws SQLException {
        if (usuario == null) throw new IllegalArgumentException("Usuário não autenticado.");
        if (itensCarrinho == null || itensCarrinho.isEmpty()) throw new IllegalArgumentException("Carrinho vazio.");

        try (Connection connection = ConnectionFactory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                Map<Integer, BigDecimal> precosAtuais = new java.util.LinkedHashMap<>();

                // O preço válido vem do PostgreSQL, não do valor que estava na sessão.
                String sqlProduto = "SELECT preco FROM produto WHERE id = ? AND ativo = TRUE FOR UPDATE";
                try (PreparedStatement produtoStatement = connection.prepareStatement(sqlProduto)) {
                    for (Map.Entry<Integer, ItemCarrinho> entry : itensCarrinho.entrySet()) {
                        int produtoId = entry.getKey();
                        int quantidade = entry.getValue().getQuantidade();
                        if (quantidade < 1) throw new SQLException("Quantidade inválida para o produto " + produtoId);
                        produtoStatement.setInt(1, produtoId);
                        try (ResultSet rs = produtoStatement.executeQuery()) {
                            if (!rs.next()) throw new SQLException("Produto indisponível: " + produtoId);
                            BigDecimal preco = rs.getBigDecimal("preco");
                            precosAtuais.put(produtoId, preco);
                            total = total.add(preco.multiply(BigDecimal.valueOf(quantidade)));
                        }
                    }
                }

                long pedidoId;
                String sqlPedido = "INSERT INTO pedido (usuario_id, total) VALUES (?, ?) RETURNING id";
                try (PreparedStatement pedidoStatement = connection.prepareStatement(sqlPedido)) {
                    pedidoStatement.setLong(1, usuario.getId());
                    pedidoStatement.setBigDecimal(2, total);
                    try (ResultSet rs = pedidoStatement.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Não foi possível gerar o pedido.");
                        pedidoId = rs.getLong("id");
                    }
                }

                String sqlItem = "INSERT INTO pedido_item (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";
                try (PreparedStatement itemStatement = connection.prepareStatement(sqlItem)) {
                    for (Map.Entry<Integer, ItemCarrinho> entry : itensCarrinho.entrySet()) {
                        itemStatement.setLong(1, pedidoId);
                        itemStatement.setInt(2, entry.getKey());
                        itemStatement.setInt(3, entry.getValue().getQuantidade());
                        itemStatement.setBigDecimal(4, precosAtuais.get(entry.getKey()));
                        itemStatement.addBatch();
                    }
                    itemStatement.executeBatch();
                }

                connection.commit();
                return pedidoId;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    public List<Pedido> listarPorUsuario(long usuarioId) throws SQLException {
        String sql = "SELECT id, data_hora, total FROM pedido WHERE usuario_id = ? ORDER BY data_hora DESC";
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, usuarioId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) pedidos.add(new Pedido(rs.getLong("id"), rs.getTimestamp("data_hora"), rs.getBigDecimal("total")));
            }
        }
        return pedidos;
    }

    public Pedido buscarPorIdEUsuario(long pedidoId, long usuarioId) throws SQLException {
        String sql = "SELECT id, data_hora, total FROM pedido WHERE id = ? AND usuario_id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, pedidoId);
            statement.setLong(2, usuarioId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? new Pedido(rs.getLong("id"), rs.getTimestamp("data_hora"), rs.getBigDecimal("total")) : null;
            }
        }
    }
}
