package br.vvs.delivery.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Cupons de desconto disponíveis, cada um com um subtotal mínimo. */
public enum Cupom {

    /** 10% de desconto no subtotal, sem valor mínimo. */
    BEMVINDO10("0.00") {
        @Override
        protected BigDecimal desconto(BigDecimal subtotal, BigDecimal taxaEntrega) {
            return subtotal.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        }
    },
    /** R$ 15,00 de desconto em pedidos a partir de R$ 60,00. */
    MENOS15("60.00") {
        @Override
        protected BigDecimal desconto(BigDecimal subtotal, BigDecimal taxaEntrega) {
            return new BigDecimal("15.00");
        }
    },
    /** Entrega grátis em pedidos a partir de R$ 40,00. */
    FRETEGRATIS("40.00") {
        @Override
        protected BigDecimal desconto(BigDecimal subtotal, BigDecimal taxaEntrega) {
            return taxaEntrega;
        }
    };

    private final BigDecimal subtotalMinimo;

    Cupom(String subtotalMinimo) {
        this.subtotalMinimo = new BigDecimal(subtotalMinimo);
    }

    protected abstract BigDecimal desconto(BigDecimal subtotal, BigDecimal taxaEntrega);

    public BigDecimal calcularDesconto(BigDecimal subtotal, BigDecimal taxaEntrega) {
        if (subtotal.compareTo(subtotalMinimo) < 0) {
            throw ErroNegocio.invalido("Cupom " + name() + " exige subtotal mínimo de " + subtotalMinimo);
        }
        return desconto(subtotal, taxaEntrega);
    }

    /** Converte o código digitado pelo cliente. Retorna null quando nenhum cupom foi informado. */
    public static Cupom porCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        String normalizado = codigo.strip().toUpperCase(Locale.ROOT);
        for (Cupom cupom : values()) {
            if (cupom.name().equals(normalizado)) {
                return cupom;
            }
        }
        throw ErroNegocio.invalido("Cupom inválido");
    }
}
