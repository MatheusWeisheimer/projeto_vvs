package br.vvs.delivery.dominio;

import java.math.BigDecimal;

/** Validações de entrada compartilhadas pelas entidades. */
public final class Validacao {

    public static final int TAMANHO_MAXIMO_NOME = 100;
    public static final BigDecimal VALOR_MAXIMO = new BigDecimal("10000.00");
    private static final int CASAS_DECIMAIS = 2;

    private Validacao() {
    }

    public static String nome(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw ErroNegocio.invalido(campo + " é obrigatório");
        }
        String limpo = valor.strip();
        if (limpo.length() > TAMANHO_MAXIMO_NOME) {
            throw ErroNegocio.invalido(campo + " deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres");
        }
        return limpo;
    }

    /** Valor monetário entre zero e {@link #VALOR_MAXIMO}, com até duas casas decimais. */
    public static BigDecimal valor(BigDecimal valor, String campo) {
        if (valor == null) {
            throw ErroNegocio.invalido(campo + " é obrigatório");
        }
        if (valor.signum() < 0 || valor.compareTo(VALOR_MAXIMO) > 0) {
            throw ErroNegocio.invalido(campo + " deve estar entre 0 e " + VALOR_MAXIMO);
        }
        if (valor.stripTrailingZeros().scale() > CASAS_DECIMAIS) {
            throw ErroNegocio.invalido(campo + " deve ter no máximo duas casas decimais");
        }
        return valor.setScale(CASAS_DECIMAIS);
    }
}
