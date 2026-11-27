package br.vvs.delivery.api;

import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.ItemCardapio;
import br.vvs.delivery.dominio.Restaurante;
import br.vvs.delivery.servico.RestauranteService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import java.math.BigDecimal;
import java.util.List;
import org.jboss.resteasy.reactive.RestResponse;

@Path("/restaurantes")
public class RestauranteResource {

    private final RestauranteService servico;

    public RestauranteResource(RestauranteService servico) {
        this.servico = servico;
    }

    public record NovoRestaurante(String nome, BigDecimal taxaEntrega) {
    }

    public record NovoItem(String nome, BigDecimal preco) {
    }

    @POST
    public RestResponse<Restaurante> cadastrar(NovoRestaurante dados) {
        if (dados == null) {
            throw ErroNegocio.invalido("Dados do restaurante são obrigatórios");
        }
        return RestResponse.status(RestResponse.Status.CREATED,
                servico.cadastrar(dados.nome(), dados.taxaEntrega()));
    }

    @GET
    public List<Restaurante> listar() {
        return servico.listar();
    }

    @GET
    @Path("/{id}")
    public Restaurante buscar(Long id) {
        return servico.buscar(id);
    }

    @POST
    @Path("/{id}/itens")
    public RestResponse<ItemCardapio> adicionarItem(Long id, NovoItem dados) {
        if (dados == null) {
            throw ErroNegocio.invalido("Dados do item são obrigatórios");
        }
        return RestResponse.status(RestResponse.Status.CREATED,
                servico.adicionarItem(id, dados.nome(), dados.preco()));
    }

    @GET
    @Path("/{id}/itens")
    public List<ItemCardapio> cardapio(Long id) {
        return servico.cardapio(id);
    }
}
