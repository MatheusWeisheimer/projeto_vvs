package br.vvs.delivery.unitario;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.vvs.delivery.dominio.Cupom;
import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.ItemPedido;
import br.vvs.delivery.dominio.Pedido;
import br.vvs.delivery.dominio.Restaurante;
import br.vvs.delivery.dominio.StatusPedido;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

class PedidoTest {

    private final Restaurante restaurante = new Restaurante("Cantina", new BigDecimal("8.00"));
    private final List<ItemPedido> itens = List.of(
            new ItemPedido("Pizza", new BigDecimal("30.00"), 2),
            new ItemPedido("Suco", new BigDecimal("7.50"), 1));

    @Test
    void calculaTotaisSemCupom() {
        Pedido pedido = new Pedido(restaurante, "Ana", itens, null);

        assertAll(
                () -> assertEquals(new BigDecimal("67.50"), pedido.getSubtotal()),
                () -> assertEquals(new BigDecimal("8.00"), pedido.getTaxaEntrega()),
                () -> assertEquals(new BigDecimal("0.00"), pedido.getDesconto()),
                () -> assertEquals(new BigDecimal("75.50"), pedido.getTotal()),
                () -> assertEquals(StatusPedido.CRIADO, pedido.getStatus()));
    }

    @Test
    void aplicaCupomNoTotal() {
        Pedido pedido = new Pedido(restaurante, "Ana", itens, Cupom.MENOS15);

        assertEquals(new BigDecimal("15.00"), pedido.getDesconto());
        assertEquals(new BigDecimal("60.50"), pedido.getTotal());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rejeitaPedidoSemItens(List<ItemPedido> vazio) {
        assertThrows(ErroNegocio.class, () -> new Pedido(restaurante, "Ana", vazio, null));
    }

    @Test
    void rejeitaPedidoSemCliente() {
        assertThrows(ErroNegocio.class, () -> new Pedido(restaurante, "", itens, null));
    }

    @Test
    void listaDeItensNaoPodeSerAlterada() {
        Pedido pedido = new Pedido(restaurante, "Ana", itens, null);

        assertThrows(UnsupportedOperationException.class, () -> pedido.getItens().clear());
    }

    @Test
    void percorreOCicloDeEntrega() {
        Pedido pedido = new Pedido(restaurante, "Ana", itens, null);

        pedido.avancar();
        pedido.avancar();
        pedido.avancar();

        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());
    }

    @Test
    void cancelaPedidoCriado() {
        Pedido pedido = new Pedido(restaurante, "Ana", itens, null);

        pedido.cancelar();

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
    }

    @Test
    void naoCancelaPedidoEmEntrega() {
        Pedido pedido = new Pedido(restaurante, "Ana", itens, null);
        pedido.avancar();
        pedido.avancar();

        ErroNegocio erro = assertThrows(ErroNegocio.class, pedido::cancelar);

        assertEquals(ErroNegocio.Tipo.CONFLITO, erro.getTipo());
        assertEquals(StatusPedido.EM_ENTREGA, pedido.getStatus());
    }
}
