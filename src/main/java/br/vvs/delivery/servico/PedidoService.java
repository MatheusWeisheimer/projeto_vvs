package br.vvs.delivery.servico;

import br.vvs.delivery.dominio.Cupom;
import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.ItemCardapio;
import br.vvs.delivery.dominio.ItemPedido;
import br.vvs.delivery.dominio.Pedido;
import br.vvs.delivery.dominio.Restaurante;
import br.vvs.delivery.repositorio.ItemCardapioRepository;
import br.vvs.delivery.repositorio.PedidoRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class PedidoService {

    private final RestauranteService restaurantes;
    private final ItemCardapioRepository cardapio;
    private final PedidoRepository pedidos;

    public PedidoService(RestauranteService restaurantes, ItemCardapioRepository cardapio,
            PedidoRepository pedidos) {
        this.restaurantes = restaurantes;
        this.cardapio = cardapio;
        this.pedidos = pedidos;
    }

    /** Item solicitado pelo cliente. */
    public record Solicitacao(Long itemId, int quantidade) {
    }

    @Transactional
    public Pedido criar(Long restauranteId, String cliente, List<Solicitacao> solicitacoes, String codigoCupom) {
        if (restauranteId == null) {
            throw ErroNegocio.invalido("Restaurante é obrigatório");
        }
        Restaurante restaurante = restaurantes.buscar(restauranteId);
        List<ItemPedido> itens = solicitacoes == null
                ? List.of()
                : solicitacoes.stream().map(s -> montarItem(restauranteId, s)).toList();
        Pedido pedido = new Pedido(restaurante, cliente, itens, Cupom.porCodigo(codigoCupom));
        pedidos.persist(pedido);
        return pedido;
    }

    private ItemPedido montarItem(Long restauranteId, Solicitacao solicitacao) {
        if (solicitacao == null || solicitacao.itemId() == null) {
            throw ErroNegocio.invalido("Item do pedido inválido");
        }
        ItemCardapio item = cardapio.findByIdOptional(solicitacao.itemId())
                .orElseThrow(() -> ErroNegocio.naoEncontrado("Item do cardápio não encontrado"));
        if (!item.getRestauranteId().equals(restauranteId)) {
            throw ErroNegocio.invalido("Item não pertence ao restaurante do pedido");
        }
        return new ItemPedido(item.getNome(), item.getPreco(), solicitacao.quantidade());
    }

    public List<Pedido> listar() {
        return pedidos.listAll(Sort.by("id"));
    }

    public Pedido buscar(Long id) {
        return pedidos.findByIdOptional(id)
                .orElseThrow(() -> ErroNegocio.naoEncontrado("Pedido não encontrado"));
    }

    @Transactional
    public Pedido avancar(Long id) {
        Pedido pedido = buscar(id);
        pedido.avancar();
        return pedido;
    }

    @Transactional
    public Pedido cancelar(Long id) {
        Pedido pedido = buscar(id);
        pedido.cancelar();
        return pedido;
    }
}
