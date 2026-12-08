package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.ProdutoDAO;
import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Produto;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/carrinho/itens")
public class CarrinhoItemServlet extends HttpServlet {
    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    private Integer obterId(HttpServletRequest request) {
        try { return Integer.valueOf(request.getParameter("id")); }
        catch (NumberFormatException | NullPointerException e) { return null; }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer id = obterId(request);
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de produto inválido.");
            return;
        }

        String operacao = request.getParameter("operacao");
        if ("aumentar".equals(operacao) || "diminuir".equals(operacao)) {
            atualizarQuantidade(request, response, id, operacao);
            return;
        }

        // POST sem operação explícita continua sendo o fluxo "Adicionar ao carrinho" da página de produtos.
        final Produto produto;
        try {
            produto = produtoDAO.buscarPorId(id);
        } catch (SQLException e) {
            getServletContext().log("Erro ao buscar produto para o carrinho.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível consultar o produto.");
            return;
        }
        if (produto == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Produto não encontrado ou inativo.");
            return;
        }

        HttpSession session = request.getSession();
        synchronized (session) {
            @SuppressWarnings("unchecked")
            Map<Integer, ItemCarrinho> cart = (Map<Integer, ItemCarrinho>) session.getAttribute("carrinho");
            if (cart == null) {
                cart = new LinkedHashMap<>();
                session.setAttribute("carrinho", cart);
            }
            ItemCarrinho item = cart.get(id);
            if (item == null) cart.put(id, new ItemCarrinho(produto));
            else item.incrementar();
        }
        response.sendRedirect(request.getContextPath() + "/carrinho");
    }

    private void atualizarQuantidade(HttpServletRequest request, HttpServletResponse response,
                                     Integer id, String operacao) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        boolean encontrado = false;
        synchronized (session) {
            @SuppressWarnings("unchecked")
            Map<Integer, ItemCarrinho> cart = (Map<Integer, ItemCarrinho>) session.getAttribute("carrinho");
            if (cart != null) {
                ItemCarrinho item = cart.get(id);
                if (item != null) {
                    encontrado = true;
                    if ("aumentar".equals(operacao)) {
                        item.incrementar();
                    } else {
                        // O botão de menos é desabilitado no JSP para quantidade 1.
                        item.decrementar();
                    }
                }
            }
        }

        if (!encontrado) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Item não encontrado no carrinho.");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/carrinho");
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer id = obterId(request);
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID inválido.");
            return;
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            synchronized (session) {
                @SuppressWarnings("unchecked")
                Map<Integer, ItemCarrinho> cart = (Map<Integer, ItemCarrinho>) session.getAttribute("carrinho");
                if (cart != null) cart.remove(id);
            }
        }
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
