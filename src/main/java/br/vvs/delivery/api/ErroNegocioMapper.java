package br.vvs.delivery.api;

import br.vvs.delivery.dominio.ErroNegocio;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/** Traduz erros de negócio em respostas HTTP. */
public class ErroNegocioMapper {

    public record Erro(String mensagem) {
    }

    @ServerExceptionMapper
    public RestResponse<Erro> mapear(ErroNegocio erro) {
        RestResponse.Status status = switch (erro.getTipo()) {
            case INVALIDO -> RestResponse.Status.BAD_REQUEST;
            case NAO_ENCONTRADO -> RestResponse.Status.NOT_FOUND;
            case CONFLITO -> RestResponse.Status.CONFLICT;
        };
        return RestResponse.status(status, new Erro(erro.getMessage()));
    }
}
