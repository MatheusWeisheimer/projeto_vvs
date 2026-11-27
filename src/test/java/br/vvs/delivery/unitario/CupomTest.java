package br.vvs.delivery.unitario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.vvs.delivery.dominio.Cupom;
import br.vvs.delivery.dominio.ErroNegocio;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class CupomTest {

    private static final BigDecimal TAXA = new BigDecimal("8.00");

    @ParameterizedTest
    @CsvSource({
        "BEMVINDO10, 100.00, 10.00",
        "BEMVINDO10, 10.05, 1.01",
        "MENOS15, 60.00, 15.00",
        "FRETEGRATIS, 40.00, 8.00",
    })
    void calculaDesconto(Cupom cupom, BigDecimal subtotal, BigDecimal esperado) {
        assertEquals(esperado, cupom.calcularDesconto(subtotal, TAXA));
    }

    @ParameterizedTest
    @CsvSource({"MENOS15, 59.99", "FRETEGRATIS, 39.99"})
    void rejeitaSubtotalAbaixoDoMinimo(Cupom cupom, BigDecimal subtotal) {
        ErroNegocio erro = assertThrows(ErroNegocio.class, () -> cupom.calcularDesconto(subtotal, TAXA));

        assertEquals(ErroNegocio.Tipo.INVALIDO, erro.getTipo());
    }

    @Test
    void reconheceCodigoIgnorandoCaixaEEspacos() {
        assertEquals(Cupom.MENOS15, Cupom.porCodigo("  menos15 "));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void semCodigoNaoHaCupom(String codigo) {
        assertNull(Cupom.porCodigo(codigo));
    }

    @Test
    void rejeitaCodigoDesconhecido() {
        assertThrows(ErroNegocio.class, () -> Cupom.porCodigo("GRATIS100"));
    }
}
