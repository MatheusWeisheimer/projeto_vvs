package br.vvs.delivery.componente;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.vvs.delivery.dominio.Cupom;
import br.vvs.delivery.dominio.ItemCardapio;
import br.vvs.delivery.dominio.ItemPedido;
import br.vvs.delivery.dominio.Pedido;
import br.vvs.delivery.dominio.Restaurante;
import br.vvs.delivery.repositorio.ItemCardapioRepository;
import br.vvs.delivery.repositorio.PedidoRepository;
import br.vvs.delivery.repositorio.RestauranteRepository;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

@QuarkusTest
class PedidoRepositoryTest {

    @Inject
    RestauranteRepository restaurantes;
    @Inject
    ItemCardapioRepository cardapio;
    @Inject
    PedidoRepository pedidos;
    @Inject
    EntityManager entityManager;

    @Test
    @TestTransaction
    void gravaERecarregaPedidoComItens() {
        Restaurante restaurante = new Restaurante("Cantina", new BigDecimal("5.00"));
        restaurantes.persist(restaurante);
        Pedido pedido = new Pedido(restaurante, "Ana", List.of(
                new ItemPedido("Pizza", new BigDecimal("30.00"), 2),
                new ItemPedido("Suco", new BigDecimal("7.50"), 1)), Cupom.MENOS15);
        pedidos.persist(pedido);
        entityManager.flush();
        entityManager.clear();

        Pedido salvo = pedidos.findById(pedido.getId());

        assertEquals(List.of("Pizza", "Suco"), salvo.getItens().stream().map(ItemPedido::getNome).toList());
        assertEquals(Cupom.MENOS15, salvo.getCupom());
        assertEquals(new BigDecimal("57.50"), salvo.getTotal());
    }

    @Test
    @TestTransaction
    void consultaItensApenasDoRestaurante() {
        cardapio.persist(new ItemCardapio(-1L, "Pizza", BigDecimal.TEN));
        cardapio.persist(new ItemCardapio(-2L, "Sushi", BigDecimal.TEN));

        List<ItemCardapio> itens = cardapio.doRestaurante(-1L);

        assertEquals(List.of("Pizza"), itens.stream().map(ItemCardapio::getNome).toList());
    }
}
