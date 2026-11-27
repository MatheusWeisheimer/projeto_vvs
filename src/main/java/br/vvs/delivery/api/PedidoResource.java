package br.vvs.delivery.api;

import br.vvs.delivery.dominio.ErroNegocio;
import br.vvs.delivery.dominio.Pedido;
import br.vvs.delivery.servico.PedidoService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import java.util.List;
import org.jboss.resteasy.reactive.RestResponse;

@Path("/pedidos")
public class PedidoResource {

    private final PedidoService servico;

    public PedidoResource(PedidoService servico) {
        this.servico = servico;
    }

    public record NovoPedido(Long restauranteId, String cliente,
            List<PedidoService.Solicitacao> itens, String cupom) {
    }

    @POST
    public RestResponse<Pedido> criar(NovoPedido dados) {
        if (dados == null) {
            throw ErroNegocio.invalido("Dados do pedido são obrigatórios");
        }
        return RestResponse.status(RestResponse.Status.CREATED,
                servico.criar(dados.restauranteId(), dados.cliente(), dados.itens(), dados.cupom()));
    }

    @GET
    public List<Pedido> listar() {
        return servico.listar();
    }

    @GET
    @Path("/{id}")
    public Pedido buscar(Long id) {
        return servico.buscar(id);
    }

    @POST
    @Path("/{id}/avancar")
    public Pedido avancar(Long id) {
        return servico.avancar(id);
    }

    @POST
    @Path("/{id}/cancelar")
    public Pedido cancelar(Long id) {
        return servico.cancelar(id);
    }
}
