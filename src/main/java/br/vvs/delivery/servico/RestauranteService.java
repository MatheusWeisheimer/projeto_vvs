package br.vvs.delivery.servico;

import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.ItemCardapio;
import br.vvs.delivery.dominio.Restaurante;
import br.vvs.delivery.repositorio.ItemCardapioRepository;
import br.vvs.delivery.repositorio.RestauranteRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class RestauranteService {

    private final RestauranteRepository restaurantes;
    private final ItemCardapioRepository itens;

    public RestauranteService(RestauranteRepository restaurantes, ItemCardapioRepository itens) {
        this.restaurantes = restaurantes;
        this.itens = itens;
    }

    @Transactional
    public Restaurante cadastrar(String nome, BigDecimal taxaEntrega) {
        Restaurante restaurante = new Restaurante(nome, taxaEntrega);
        restaurantes.persist(restaurante);
        return restaurante;
    }

    public List<Restaurante> listar() {
        return restaurantes.listAll(Sort.by("id"));
    }

    public Restaurante buscar(Long id) {
        return restaurantes.findByIdOptional(id)
                .orElseThrow(() -> ErroNegocio.naoEncontrado("Restaurante não encontrado"));
    }

    @Transactional
    public ItemCardapio adicionarItem(Long restauranteId, String nome, BigDecimal preco) {
        buscar(restauranteId);
        ItemCardapio item = new ItemCardapio(restauranteId, nome, preco);
        itens.persist(item);
        return item;
    }

    public List<ItemCardapio> cardapio(Long restauranteId) {
        buscar(restauranteId);
        return itens.doRestaurante(restauranteId);
    }
}
