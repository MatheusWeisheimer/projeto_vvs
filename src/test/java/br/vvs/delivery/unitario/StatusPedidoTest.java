package br.vvs.delivery.unitario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.StatusPedido;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class StatusPedidoTest {

    @ParameterizedTest
    @CsvSource({"CRIADO, EM_PREPARO", "EM_PREPARO, EM_ENTREGA", "EM_ENTREGA, ENTREGUE"})
    void avancaParaOProximo(StatusPedido atual, StatusPedido esperado) {
        assertEquals(esperado, atual.proximo());
    }

    @ParameterizedTest
    @EnumSource(names = {"ENTREGUE", "CANCELADO"})
    void estadoFinalNaoAvanca(StatusPedido status) {
        ErroNegocio erro = assertThrows(ErroNegocio.class, status::proximo);

        assertEquals(ErroNegocio.Tipo.CONFLITO, erro.getTipo());
    }

    @ParameterizedTest
    @CsvSource({
        "CRIADO, true",
        "EM_PREPARO, true",
        "EM_ENTREGA, false",
        "ENTREGUE, false",
        "CANCELADO, false",
    })
    void defineQuandoPodeCancelar(StatusPedido status, boolean esperado) {
        assertEquals(esperado, status.podeCancelar());
    }
}
