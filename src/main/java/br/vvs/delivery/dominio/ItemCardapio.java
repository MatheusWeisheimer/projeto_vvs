package br.vvs.delivery.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.math.BigDecimal;

// Os getters são necessários para a serialização em JSON; as regras de negócio ficam na própria classe.
@SuppressWarnings("PMD.DataClass")
@Entity
public class ItemCardapio {

    @Id
    @GeneratedValue
    private Long id;
    private Long restauranteId;
    private String nome;
    private BigDecimal preco;

    protected ItemCardapio() {
        // exigido pelo JPA
    }

    public ItemCardapio(Long restauranteId, String nome, BigDecimal preco) {
        this.restauranteId = restauranteId;
        this.nome = Validacao.nome(nome, "Nome do item");
        this.preco = Validacao.valor(preco, "Preço");
        if (this.preco.signum() == 0) {
            throw ErroNegocio.invalido("Preço deve ser maior que zero");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getRestauranteId() {
        return restauranteId;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }
}
