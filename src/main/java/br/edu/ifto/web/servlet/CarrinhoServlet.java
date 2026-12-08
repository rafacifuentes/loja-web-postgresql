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

@WebServlet("/carrinho")
public class CarrinhoServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        List<ItemCarrinho> items = new ArrayList<>();
        int quantity = 0;
        BigDecimal total = BigDecimal.ZERO;
        if (session != null) {
            synchronized (session) {
                @SuppressWarnings("unchecked")
                Map<Integer, ItemCarrinho> cart = (Map<Integer, ItemCarrinho>) session.getAttribute("carrinho");
                if (cart != null) items = new ArrayList<>(cart.values());
            }
        }
        for (ItemCarrinho item : items) {
            quantity += item.getQuantidade();
            total = total.add(item.getSubtotal());
        }
        request.setAttribute("itens", items);
        request.setAttribute("quantidadeTotal", quantity);
        request.setAttribute("valorTotal", total);
        request.getRequestDispatcher("/WEB-INF/views/carrinho.jsp").forward(request, response);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            synchronized (session) { session.removeAttribute("carrinho"); }
        }
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
