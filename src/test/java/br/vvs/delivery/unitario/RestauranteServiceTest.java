package br.vvs.delivery.unitario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.ItemCardapio;
import br.vvs.delivery.dominio.Restaurante;
import br.vvs.delivery.repositorio.ItemCardapioRepository;
import br.vvs.delivery.repositorio.RestauranteRepository;
import br.vvs.delivery.servico.RestauranteService;
import io.quarkus.panache.common.Sort;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RestauranteServiceTest {

    @Mock
    private RestauranteRepository restaurantes;
    @Mock
    private ItemCardapioRepository itens;
    @InjectMocks
    private RestauranteService servico;

    private final Restaurante cantina = new Restaurante("Cantina", BigDecimal.ONE);

    @Test
    void cadastraEPersiste() {
        Restaurante criado = servico.cadastrar("Cantina", BigDecimal.ONE);

        assertEquals("Cantina", criado.getNome());
        verify(restaurantes).persist(criado);
    }

    @Test
    void naoPersisteRestauranteInvalido() {
        assertThrows(ErroNegocio.class, () -> servico.cadastrar("", BigDecimal.ONE));

        verifyNoInteractions(restaurantes);
    }

    @Test
    void listaRestaurantes() {
        when(restaurantes.listAll(any(Sort.class))).thenReturn(List.of(cantina));

        assertEquals(List.of(cantina), servico.listar());
    }

    @Test
    void buscaExistente() {
        when(restaurantes.findByIdOptional(1L)).thenReturn(Optional.of(cantina));

        assertSame(cantina, servico.buscar(1L));
    }

    @Test
    void falhaAoBuscarInexistente() {
        when(restaurantes.findByIdOptional(9L)).thenReturn(Optional.empty());

        ErroNegocio erro = assertThrows(ErroNegocio.class, () -> servico.buscar(9L));

        assertEquals(ErroNegocio.Tipo.NAO_ENCONTRADO, erro.getTipo());
    }

    @Test
    void adicionaItemAoCardapio() {
        when(restaurantes.findByIdOptional(1L)).thenReturn(Optional.of(cantina));

        ItemCardapio item = servico.adicionarItem(1L, "Pizza", BigDecimal.TEN);

        assertEquals(1L, item.getRestauranteId());
        verify(itens).persist(item);
    }

    @Test
    void naoAdicionaItemEmRestauranteInexistente() {
        when(restaurantes.findByIdOptional(9L)).thenReturn(Optional.empty());

        assertThrows(ErroNegocio.class, () -> servico.adicionarItem(9L, "Pizza", BigDecimal.TEN));

        verify(itens, never()).persist(any(ItemCardapio.class));
    }

    @Test
    void consultaCardapio() {
        ItemCardapio item = new ItemCardapio(1L, "Pizza", BigDecimal.TEN);
        when(restaurantes.findByIdOptional(1L)).thenReturn(Optional.of(cantina));
        when(itens.doRestaurante(1L)).thenReturn(List.of(item));

        assertEquals(List.of(item), servico.cardapio(1L));
    }
}
