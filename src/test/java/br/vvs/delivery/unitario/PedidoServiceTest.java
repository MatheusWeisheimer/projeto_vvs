package br.vvs.delivery.unitario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.vvs.delivery.dominio.Cupom;
import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.ItemCardapio;
import br.vvs.delivery.dominio.ItemPedido;
import br.vvs.delivery.dominio.Pedido;
import br.vvs.delivery.dominio.Restaurante;
import br.vvs.delivery.dominio.StatusPedido;
import br.vvs.delivery.repositorio.ItemCardapioRepository;
import br.vvs.delivery.repositorio.PedidoRepository;
import br.vvs.delivery.servico.PedidoService;
import br.vvs.delivery.servico.PedidoService.Solicitacao;
import br.vvs.delivery.servico.RestauranteService;
import io.quarkus.panache.common.Sort;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private RestauranteService restaurantes;
    @Mock
    private ItemCardapioRepository cardapio;
    @Mock
    private PedidoRepository pedidos;
    @InjectMocks
    private PedidoService servico;

    private final Restaurante cantina = new Restaurante("Cantina", new BigDecimal("5.00"));
    private final ItemCardapio pizza = new ItemCardapio(1L, "Pizza", new BigDecimal("30.00"));

    @Test
    void criaPedidoComPrecoDoCardapio() {
        when(restaurantes.buscar(1L)).thenReturn(cantina);
        when(cardapio.findByIdOptional(10L)).thenReturn(Optional.of(pizza));

        Pedido pedido = servico.criar(1L, "Ana", List.of(new Solicitacao(10L, 2)), "BEMVINDO10");

        assertEquals(new BigDecimal("60.00"), pedido.getSubtotal());
        assertEquals(new BigDecimal("59.00"), pedido.getTotal());
        assertEquals(Cupom.BEMVINDO10, pedido.getCupom());
        assertEquals("Pizza", pedido.getItens().get(0).getNome());
        verify(pedidos).persist(pedido);
    }

    @Test
    void exigeRestaurante() {
        assertThrows(ErroNegocio.class, () -> servico.criar(null, "Ana", List.of(), null));

        verify(pedidos, never()).persist(any(Pedido.class));
    }

    @Test
    void propagaRestauranteInexistente() {
        when(restaurantes.buscar(9L)).thenThrow(ErroNegocio.naoEncontrado("Restaurante não encontrado"));

        assertFalhaNaCriacao(9L, List.of(new Solicitacao(10L, 1)), ErroNegocio.Tipo.NAO_ENCONTRADO);
    }

    @Test
    void rejeitaListaDeItensAusente() {
        when(restaurantes.buscar(1L)).thenReturn(cantina);

        assertFalhaNaCriacao(1L, null, ErroNegocio.Tipo.INVALIDO);
    }

    @Test
    void rejeitaItemNulo() {
        when(restaurantes.buscar(1L)).thenReturn(cantina);

        assertFalhaNaCriacao(1L, Collections.singletonList(null), ErroNegocio.Tipo.INVALIDO);
    }

    @Test
    void rejeitaItemSemIdentificador() {
        when(restaurantes.buscar(1L)).thenReturn(cantina);

        assertFalhaNaCriacao(1L, List.of(new Solicitacao(null, 1)), ErroNegocio.Tipo.INVALIDO);
    }

    @Test
    void rejeitaItemInexistente() {
        when(restaurantes.buscar(1L)).thenReturn(cantina);
        when(cardapio.findByIdOptional(99L)).thenReturn(Optional.empty());

        assertFalhaNaCriacao(1L, List.of(new Solicitacao(99L, 1)), ErroNegocio.Tipo.NAO_ENCONTRADO);
    }

    @Test
    void rejeitaItemDeOutroRestaurante() {
        when(restaurantes.buscar(2L)).thenReturn(cantina);
        when(cardapio.findByIdOptional(10L)).thenReturn(Optional.of(pizza));

        assertFalhaNaCriacao(2L, List.of(new Solicitacao(10L, 1)), ErroNegocio.Tipo.INVALIDO);
    }

    @Test
    void listaPedidos() {
        Pedido pedido = novoPedido();
        when(pedidos.listAll(any(Sort.class))).thenReturn(List.of(pedido));

        assertEquals(List.of(pedido), servico.listar());
    }

    @Test
    void falhaAoBuscarPedidoInexistente() {
        when(pedidos.findByIdOptional(9L)).thenReturn(Optional.empty());

        ErroNegocio erro = assertThrows(ErroNegocio.class, () -> servico.buscar(9L));

        assertEquals(ErroNegocio.Tipo.NAO_ENCONTRADO, erro.getTipo());
    }

    @Test
    void avancaPedido() {
        Pedido pedido = novoPedido();
        when(pedidos.findByIdOptional(1L)).thenReturn(Optional.of(pedido));

        assertSame(pedido, servico.avancar(1L));
        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
    }

    @Test
    void cancelaPedido() {
        Pedido pedido = novoPedido();
        when(pedidos.findByIdOptional(1L)).thenReturn(Optional.of(pedido));

        assertSame(pedido, servico.cancelar(1L));
        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
    }

    private Pedido novoPedido() {
        return new Pedido(cantina, "Ana", List.of(new ItemPedido("Pizza", BigDecimal.TEN, 1)), null);
    }

    private void assertFalhaNaCriacao(Long restauranteId, List<Solicitacao> itens, ErroNegocio.Tipo tipo) {
        ErroNegocio erro = assertThrows(ErroNegocio.class,
                () -> servico.criar(restauranteId, "Ana", itens, null));

        assertEquals(tipo, erro.getTipo());
        verify(pedidos, never()).persist(any(Pedido.class));
    }
}
