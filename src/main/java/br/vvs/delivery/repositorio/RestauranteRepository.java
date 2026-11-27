package br.vvs.delivery.repositorio;

import br.vvs.delivery.dominio.Restaurante;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RestauranteRepository implements PanacheRepository<Restaurante> {
}
