package br.vvs.delivery.componente;

import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.util.Map;

/** Atalhos para preparar dados pela API. */
final class ClienteApi {

    private ClienteApi() {
    }

    static ValidatableResponse post(String caminho, Object corpo) {
        return given().contentType(ContentType.JSON).body(corpo).when().post(caminho).then();
    }

    static int criarRestaurante(String nome, double taxa) {
        return post("/restaurantes", Map.of("nome", nome, "taxaEntrega", taxa))
                .statusCode(201).extract().path("id");
    }

    static int criarItem(int restauranteId, String nome, double preco) {
        return post("/restaurantes/" + restauranteId + "/itens", Map.of("nome", nome, "preco", preco))
                .statusCode(201).extract().path("id");
    }
}
