package br.vvs.delivery.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Restaurante {

    @Id
    @GeneratedValue
    private Long id;
    private String nome;
    private BigDecimal taxaEntrega;

    protected Restaurante() {
        // exigido pelo JPA
    }

    public Restaurante(String nome, BigDecimal taxaEntrega) {
        this.nome = Validacao.nome(nome, "Nome do restaurante");
        this.taxaEntrega = Validacao.valor(taxaEntrega, "Taxa de entrega");
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getTaxaEntrega() {
        return taxaEntrega;
    }
}
