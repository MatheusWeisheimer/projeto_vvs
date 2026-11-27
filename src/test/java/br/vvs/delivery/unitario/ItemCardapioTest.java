package br.vvs.delivery.unitario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.ItemCardapio;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ItemCardapioTest {

    @Test
    void criaItemValido() {
        ItemCardapio item = new ItemCardapio(1L, "Pizza", new BigDecimal("30.5"));

        assertEquals(1L, item.getRestauranteId());
        assertEquals("Pizza", item.getNome());
        assertEquals(new BigDecimal("30.50"), item.getPreco());
    }

    @Test
    void rejeitaPrecoZero() {
        ErroNegocio erro = assertThrows(ErroNegocio.class,
                () -> new ItemCardapio(1L, "Pizza", BigDecimal.ZERO));

        assertEquals("Preço deve ser maior que zero", erro.getMessage());
    }

    @Test
    void rejeitaNomeVazio() {
        assertThrows(ErroNegocio.class, () -> new ItemCardapio(1L, " ", BigDecimal.ONE));
    }
}
