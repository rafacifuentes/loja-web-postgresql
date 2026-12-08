package br.edu.ifto.web.model;

import java.math.BigDecimal;

public class Produto {
    private final int id;
    private final String nome;
    private final String descricao;
    private final BigDecimal preco;
    private final String icone;
    private final boolean ativo;

    public Produto(int id, String nome, String descricao, BigDecimal preco, String icone, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.icone = icone;
        this.ativo = ativo;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public BigDecimal getPreco() { return preco; }
    public String getIcone() { return icone; }
    public boolean isAtivo() { return ativo; }
}
