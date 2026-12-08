package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.ItemCarrinho;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        List<ItemCarrinho> items = new ArrayList<>();
        if (session != null) {
            synchronized (session) {
                @SuppressWarnings("unchecked")
                Map<Integer, ItemCarrinho> cart = (Map<Integer, ItemCarrinho>) session.getAttribute("carrinho");
                if (cart != null) items.addAll(cart.values());
            }
        }
        if (items.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/carrinho");
            return;
        }
        prepararResumo(request, items);
        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }

    static void prepararResumo(HttpServletRequest request, List<ItemCarrinho> items) {
        BigDecimal total = BigDecimal.ZERO;
        int quantity = 0;
        for (ItemCarrinho item : items) {
            total = total.add(item.getSubtotal());
            quantity += item.getQuantidade();
        }
        request.setAttribute("itens", items);
        request.setAttribute("quantidadeTotal", quantity);
        request.setAttribute("valorTotal", total);
    }
}
