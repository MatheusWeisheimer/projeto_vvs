package br.vvs.delivery.dominio;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Os getters são necessários para a serialização em JSON; as regras de negócio ficam na própria classe.
@SuppressWarnings("PMD.DataClass")
@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue
    private Long id;
    private Long restauranteId;
    private String cliente;

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    private List<ItemPedido> itens;

    @Enumerated(EnumType.STRING)
    private Cupom cupom;

    private BigDecimal subtotal;
    private BigDecimal taxaEntrega;
    private BigDecimal desconto;
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    private StatusPedido status;

    protected Pedido() {
        // exigido pelo JPA
    }

    public Pedido(Restaurante restaurante, String cliente, List<ItemPedido> itens, Cupom cupom) {
        this.restauranteId = restaurante.getId();
        this.cliente = Validacao.nome(cliente, "Nome do cliente");
        if (itens == null || itens.isEmpty()) {
            throw ErroNegocio.invalido("O pedido deve ter ao menos um item");
        }
        this.itens = new ArrayList<>(itens);
        this.cupom = cupom;
        this.subtotal = itens.stream().map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.taxaEntrega = restaurante.getTaxaEntrega();
        this.desconto = cupom == null
                ? BigDecimal.ZERO.setScale(2)
                : cupom.calcularDesconto(subtotal, taxaEntrega);
        this.total = subtotal.add(taxaEntrega).subtract(desconto);
        this.status = StatusPedido.CRIADO;
    }

    public void avancar() {
        status = status.proximo();
    }

    public void cancelar() {
        if (!status.podeCancelar()) {
            throw ErroNegocio.conflito("Pedido " + status + " não pode ser cancelado");
        }
        status = StatusPedido.CANCELADO;
    }

    public Long getId() {
        return id;
    }

    public Long getRestauranteId() {
        return restauranteId;
    }

    public String getCliente() {
        return cliente;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public Cupom getCupom() {
        return cupom;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTaxaEntrega() {
        return taxaEntrega;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public StatusPedido getStatus() {
        return status;
    }
}
