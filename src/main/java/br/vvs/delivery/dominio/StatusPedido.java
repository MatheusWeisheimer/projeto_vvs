package br.vvs.delivery.dominio;

public enum StatusPedido {

    CRIADO,
    EM_PREPARO,
    EM_ENTREGA,
    ENTREGUE,
    CANCELADO;

    public StatusPedido proximo() {
        return switch (this) {
            case CRIADO -> EM_PREPARO;
            case EM_PREPARO -> EM_ENTREGA;
            case EM_ENTREGA -> ENTREGUE;
            case ENTREGUE, CANCELADO -> throw ErroNegocio.conflito("Pedido " + this + " não pode avançar");
        };
    }

    /** Só é possível cancelar antes de o pedido sair para entrega. */
    public boolean podeCancelar() {
        return this == CRIADO || this == EM_PREPARO;
    }
}
