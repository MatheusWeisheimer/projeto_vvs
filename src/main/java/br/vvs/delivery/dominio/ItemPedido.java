package br.vvs.delivery.dominio;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/** Cópia do nome e do preço do item no momento do pedido. */
// Os getters são necessários para a serialização em JSON; as regras de negócio ficam na própria classe.
@SuppressWarnings("PMD.DataClass")
@Embeddable
public class ItemPedido {

    public static final int QUANTIDADE_MAXIMA = 99;

    private String nome;
    private BigDecimal precoUnitario;
    private int quantidade;

    protected ItemPedido() {
        // exigido pelo JPA
    }

    public ItemPedido(String nome, BigDecimal precoUnitario, int quantidade) {
        if (quantidade < 1 || quantidade > QUANTIDADE_MAXIMA) {
            throw ErroNegocio.invalido("Quantidade deve estar entre 1 e " + QUANTIDADE_MAXIMA);
        }
        this.nome = nome;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
    }

    public BigDecimal subtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
