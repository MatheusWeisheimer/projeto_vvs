package br.vvs.delivery.unitario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.ItemPedido;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ItemPedidoTest {

    @ParameterizedTest
    @CsvSource({"1, 12.50", "2, 25.00", "99, 1237.50"})
    void calculaSubtotal(int quantidade, BigDecimal esperado) {
        ItemPedido item = new ItemPedido("Suco", new BigDecimal("12.50"), quantidade);

        assertEquals(esperado, item.subtotal());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 100})
    void rejeitaQuantidadeForaDosLimites(int quantidade) {
        assertThrows(ErroNegocio.class, () -> new ItemPedido("Suco", BigDecimal.ONE, quantidade));
    }
}
