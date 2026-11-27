package br.vvs.delivery.componente;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.ValidatableResponse;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@QuarkusTest
class PedidoApiTest {

    private int restaurante;
    private int pizza;

    @BeforeEach
    void prepararCardapio() {
        restaurante = ClienteApi.criarRestaurante("Cantina", 8);
        pizza = ClienteApi.criarItem(restaurante, "Pizza", 30);
    }

    private ValidatableResponse pedir(int quantidade, String cupom) {
        return ClienteApi.post("/pedidos", Map.of(
                "restauranteId", restaurante,
                "cliente", "Ana",
                "itens", List.of(Map.of("itemId", pizza, "quantidade", quantidade)),
                "cupom", cupom));
    }

    private int criarPedido() {
        return pedir(1, "").statusCode(201).extract().path("id");
    }

    private ValidatableResponse acao(int pedido, String nome) {
        return given().when().post("/pedidos/" + pedido + "/" + nome).then();
    }

    @Test
    void criaEConsultaPedido() {
        int id = pedir(2, "")
                .statusCode(201)
                .body("status", equalTo("CRIADO"))
                .body("cupom", nullValue())
                .body("subtotal", equalTo(60.0f))
                .body("taxaEntrega", equalTo(8.0f))
                .body("desconto", equalTo(0.0f))
                .body("total", equalTo(68.0f))
                .extract().path("id");

        given().when().get("/pedidos/" + id).then()
                .statusCode(200)
                .body("itens[0].nome", equalTo("Pizza"))
                .body("itens[0].quantidade", equalTo(2));
        given().when().get("/pedidos").then().statusCode(200).body("id", hasItem(id));
    }

    @ParameterizedTest
    @CsvSource({"BEMVINDO10, 6.0, 62.0", "MENOS15, 15.0, 53.0", "FRETEGRATIS, 8.0, 60.0"})
    void aplicaCupom(String cupom, float desconto, float total) {
        pedir(2, cupom)
                .statusCode(201)
                .body("desconto", equalTo(desconto))
                .body("total", equalTo(total));
    }

    @ParameterizedTest
    @ValueSource(strings = {"INEXISTENTE", "MENOS15", "' OR '1'='1"})
    void rejeitaCupomInaplicavel(String cupom) {
        pedir(1, cupom).statusCode(400);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 100})
    void rejeitaQuantidadeInvalida(int quantidade) {
        pedir(quantidade, "").statusCode(400);
    }

    @Test
    void rejeitaQuantidadeFracionada() {
        ClienteApi.post("/pedidos", """
                {"restauranteId": %d, "cliente": "Ana", "itens": [{"itemId": %d, "quantidade": 1.9}]}
                """.formatted(restaurante, pizza))
                .statusCode(400);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{}",
        "null",
        "{\"cliente\": \"Ana\", \"itens\": []}",
        "{\"restauranteId\": %d, \"cliente\": \"Ana\"}",
        "{\"restauranteId\": %d, \"cliente\": \"Ana\", \"itens\": []}",
        "{\"restauranteId\": %d, \"cliente\": \"Ana\", \"itens\": [null]}",
        "{\"restauranteId\": %d, \"cliente\": \"Ana\", \"itens\": [{\"quantidade\": 1}]}",
    })
    void rejeitaPedidoMalFormado(String corpo) {
        ClienteApi.post("/pedidos", corpo.formatted(restaurante)).statusCode(400);
    }

    @Test
    void rejeitaItemDeOutroRestaurante() {
        int outro = ClienteApi.criarRestaurante("Outro", 1);
        int sushi = ClienteApi.criarItem(outro, "Sushi", 20);

        ClienteApi.post("/pedidos", Map.of(
                "restauranteId", restaurante,
                "cliente", "Ana",
                "itens", List.of(Map.of("itemId", sushi, "quantidade", 1))))
                .statusCode(400)
                .body("mensagem", equalTo("Item não pertence ao restaurante do pedido"));
    }

    @Test
    void retorna404ParaReferenciasInexistentes() {
        ClienteApi.post("/pedidos", Map.of("restauranteId", 999_999, "cliente", "Ana")).statusCode(404);
        ClienteApi.post("/pedidos", Map.of(
                "restauranteId", restaurante,
                "cliente", "Ana",
                "itens", List.of(Map.of("itemId", 999_999, "quantidade", 1))))
                .statusCode(404);
        given().when().get("/pedidos/999999").then().statusCode(404);
        acao(999_999, "avancar").statusCode(404);
        acao(999_999, "cancelar").statusCode(404);
    }

    @Test
    void avancaAteEntregueEPersisteOStatus() {
        int id = criarPedido();

        acao(id, "avancar").statusCode(200).body("status", equalTo("EM_PREPARO"));
        acao(id, "avancar").statusCode(200).body("status", equalTo("EM_ENTREGA"));
        acao(id, "avancar").statusCode(200).body("status", equalTo("ENTREGUE"));
        acao(id, "avancar").statusCode(409);

        given().when().get("/pedidos/" + id).then().body("status", equalTo("ENTREGUE"));
    }

    @Test
    void cancelaEImpedeNovasTransicoes() {
        int id = criarPedido();

        acao(id, "cancelar").statusCode(200).body("status", equalTo("CANCELADO"));
        acao(id, "cancelar").statusCode(409);
        acao(id, "avancar").statusCode(409);
    }

    @Test
    void naoCancelaPedidoEmEntrega() {
        int id = criarPedido();
        acao(id, "avancar");
        acao(id, "avancar");

        acao(id, "cancelar")
                .statusCode(409)
                .body("mensagem", equalTo("Pedido EM_ENTREGA não pode ser cancelado"));
        given().when().get("/pedidos/" + id).then().body("status", equalTo("EM_ENTREGA"));
    }
}
