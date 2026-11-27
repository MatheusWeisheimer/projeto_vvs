package br.vvs.delivery.unitario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.Restaurante;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class RestauranteTest {

    @Test
    void normalizaNomeETaxa() {
        Restaurante restaurante = new Restaurante("  Cantina  ", new BigDecimal("5"));

        assertEquals("Cantina", restaurante.getNome());
        assertEquals(new BigDecimal("5.00"), restaurante.getTaxaEntrega());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejeitaNomeVazio(String nome) {
        ErroNegocio erro = assertThrows(ErroNegocio.class, () -> new Restaurante(nome, BigDecimal.ONE));

        assertEquals(ErroNegocio.Tipo.INVALIDO, erro.getTipo());
    }

    @Test
    void aceitaNomeNoLimiteERejeitaAcima() {
        String limite = "a".repeat(100);

        assertEquals(limite, new Restaurante(limite, BigDecimal.ONE).getNome());
        assertThrows(ErroNegocio.class, () -> new Restaurante(limite + "a", BigDecimal.ONE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.01", "10000.00", "7.500"})
    void aceitaTaxaValida(String taxa) {
        BigDecimal valor = new BigDecimal(taxa);

        assertEquals(0, valor.compareTo(new Restaurante("Cantina", valor).getTaxaEntrega()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "10000.01", "1.001"})
    void rejeitaTaxaInvalida(String taxa) {
        BigDecimal valor = new BigDecimal(taxa);

        assertThrows(ErroNegocio.class, () -> new Restaurante("Cantina", valor));
    }

    @Test
    void rejeitaTaxaAusente() {
        assertThrows(ErroNegocio.class, () -> new Restaurante("Cantina", null));
    }
}
