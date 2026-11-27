package br.vvs.delivery.componente;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@QuarkusTest
class RestauranteApiTest {

    @Test
    void cadastraEConsultaRestaurante() {
        int id = ClienteApi.post("/restaurantes", Map.of("nome", "Cantina", "taxaEntrega", 6.5))
                .statusCode(201)
                .body("id", notNullValue())
                .body("nome", equalTo("Cantina"))
                .body("taxaEntrega", equalTo(6.5f))
                .extract().path("id");

        given().when().get("/restaurantes/" + id).then().statusCode(200).body("nome", equalTo("Cantina"));
        given().when().get("/restaurantes").then().statusCode(200).body("id", hasItem(id));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{}",
        "null",
        "{\"nome\": \"\", \"taxaEntrega\": 5}",
        "{\"nome\": \"Cantina\"}",
        "{\"nome\": \"Cantina\", \"taxaEntrega\": -1}",
        "{\"nome\": \"Cantina\", \"taxaEntrega\": 1.999}",
        "{\"nome\": \"Cantina\", \"taxaEntrega\": 1e100}",
        "{\"nome\": \"Cantina\", \"taxaEntrega\": \"abc\"}",
        "{nome",
    })
    void rejeitaCadastroInvalido(String corpo) {
        ClienteApi.post("/restaurantes", corpo).statusCode(400);
    }

    @Test
    void rejeitaCadastroSemCorpo() {
        given().contentType(ContentType.JSON).when().post("/restaurantes").then()
                .statusCode(400)
                .body("mensagem", equalTo("Dados do restaurante são obrigatórios"));
    }

    @Test
    void rejeitaFormatoNaoSuportado() {
        given().contentType(ContentType.TEXT).body("Cantina").when().post("/restaurantes").then()
                .statusCode(415);
    }

    @Test
    void retorna404ParaRestauranteInexistente() {
        given().when().get("/restaurantes/999999").then()
                .statusCode(404)
                .body("mensagem", equalTo("Restaurante não encontrado"));
    }

    @Test
    void montaCardapioSeparadoPorRestaurante() {
        int cantina = ClienteApi.criarRestaurante("Cantina", 5);
        int outro = ClienteApi.criarRestaurante("Outro", 5);
        ClienteApi.criarItem(cantina, "Pizza", 30);
        ClienteApi.criarItem(cantina, "Suco", 7.5);

        given().when().get("/restaurantes/" + cantina + "/itens").then()
                .statusCode(200)
                .body("nome", contains("Pizza", "Suco"))
                .body("preco", contains(30.0f, 7.5f));
        given().when().get("/restaurantes/" + outro + "/itens").then()
                .statusCode(200)
                .body("", empty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "null", "{\"nome\": \"Pizza\", \"preco\": 0}", "{\"preco\": 10}"})
    void rejeitaItemInvalido(String corpo) {
        int id = ClienteApi.criarRestaurante("Cantina", 5);

        ClienteApi.post("/restaurantes/" + id + "/itens", corpo).statusCode(400);
    }

    @Test
    void retorna404NoCardapioDeRestauranteInexistente() {
        ClienteApi.post("/restaurantes/999999/itens", Map.of("nome", "Pizza", "preco", 10)).statusCode(404);
        given().when().get("/restaurantes/999999/itens").then().statusCode(404);
    }
}
