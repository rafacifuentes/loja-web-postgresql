package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class ItemCarrinho implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Produto produto;
    private int quantidade;

    public ItemCarrinho(Produto produto) {
        this.produto = produto;
        this.quantidade = 1;
    }

    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public void incrementar() { quantidade++; }

    /** Reduz a quantidade sem permitir valores menores que um. */
    public void decrementar() {
        if (quantidade > 1) {
            quantidade--;
        }
    }
    public BigDecimal getSubtotal() {
        return produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
    }
}
