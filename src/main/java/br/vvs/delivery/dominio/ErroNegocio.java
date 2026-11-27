package br.vvs.delivery.dominio;

/** Violação de uma regra de negócio. O tipo indica a natureza do erro. */
public class ErroNegocio extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Tipo tipo;

    public enum Tipo { INVALIDO, NAO_ENCONTRADO, CONFLITO }

    public ErroNegocio(Tipo tipo, String mensagem) {
        super(mensagem);
        this.tipo = tipo;
    }

    public static ErroNegocio invalido(String mensagem) {
        return new ErroNegocio(Tipo.INVALIDO, mensagem);
    }

    public static ErroNegocio naoEncontrado(String mensagem) {
        return new ErroNegocio(Tipo.NAO_ENCONTRADO, mensagem);
    }

    public static ErroNegocio conflito(String mensagem) {
        return new ErroNegocio(Tipo.CONFLITO, mensagem);
    }

    public Tipo getTipo() {
        return tipo;
    }
}
