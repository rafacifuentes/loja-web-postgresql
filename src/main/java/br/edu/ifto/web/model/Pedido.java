package br.edu.ifto.web.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Pedido {
    private final long id;
    private final Timestamp dataHora;
    private final BigDecimal total;

    public Pedido(long id, Timestamp dataHora, BigDecimal total) {
        this.id = id;
        this.dataHora = dataHora;
        this.total = total;
    }

    public long getId() { return id; }
    public Timestamp getDataHora() { return dataHora; }
    public BigDecimal getTotal() { return total; }
}
