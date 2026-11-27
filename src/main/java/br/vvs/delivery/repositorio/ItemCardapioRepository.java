package br.vvs.delivery.repositorio;

import br.vvs.delivery.dominio.ItemCardapio;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ItemCardapioRepository implements PanacheRepository<ItemCardapio> {

    public List<ItemCardapio> doRestaurante(Long restauranteId) {
        return list("restauranteId", Sort.by("id"), restauranteId);
    }
}
