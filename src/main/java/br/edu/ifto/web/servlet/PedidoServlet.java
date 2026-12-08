package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.PedidoDAO;
import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/pedidos")
public class PedidoServlet extends HttpServlet {
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        long pedidoId;
        try {
            // Mantém o carrinho protegido contra alterações concorrentes durante a confirmação.
            synchronized (session) {
                @SuppressWarnings("unchecked")
                Map<Integer, ItemCarrinho> cart = (Map<Integer, ItemCarrinho>) session.getAttribute("carrinho");
                if (cart == null || cart.isEmpty()) {
                    response.sendRedirect(request.getContextPath() + "/carrinho");
                    return;
                }
                Map<Integer, ItemCarrinho> snapshot = new LinkedHashMap<>(cart);
                pedidoId = pedidoDAO.criarPedido(usuario, snapshot);
                // Só limpa depois de o DAO confirmar a transação.
                session.removeAttribute("carrinho");
            }
            response.sendRedirect(request.getContextPath() + "/pedidos?id=" + pedidoId);
        } catch (SQLException | RuntimeException e) {
            getServletContext().log("Falha ao gravar pedido. O carrinho foi preservado.", e);
            List<ItemCarrinho> items = obterItens(session);
            CheckoutServlet.prepararResumo(request, items);
            request.setAttribute("erro", "Não foi possível confirmar o pedido. Seu carrinho foi preservado. Tente novamente.");
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        String idParametro = request.getParameter("id");
        try {
            if (idParametro != null && !idParametro.isBlank()) {
                long id = Long.parseLong(idParametro);
                Pedido pedido = pedidoDAO.buscarPorIdEUsuario(id, usuario.getId());
                if (pedido == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Pedido não encontrado.");
                    return;
                }
                request.setAttribute("pedido", pedido);
                request.getRequestDispatcher("/WEB-INF/views/pedido-sucesso.jsp").forward(request, response);
                return;
            }
            request.setAttribute("pedidos", pedidoDAO.listarPorUsuario(usuario.getId()));
            request.getRequestDispatcher("/WEB-INF/views/pedidos.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Número de pedido inválido.");
        } catch (SQLException e) {
            getServletContext().log("Erro ao consultar pedidos.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Não foi possível consultar os pedidos.");
        }
    }

    private List<ItemCarrinho> obterItens(HttpSession session) {
        List<ItemCarrinho> items = new ArrayList<>();
        synchronized (session) {
            @SuppressWarnings("unchecked")
            Map<Integer, ItemCarrinho> cart = (Map<Integer, ItemCarrinho>) session.getAttribute("carrinho");
            if (cart != null) items.addAll(cart.values());
        }
        return items;
    }
}
