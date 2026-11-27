package br.vvs.delivery.sistema;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusIntegrationTest;
import java.net.URL;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

/** Testes de sistema: o usuário interage pelo navegador com a aplicação empacotada. */
@QuarkusIntegrationTest
class DeliveryIT {

    private static Playwright playwright;
    private static Browser navegador;

    @TestHTTPResource("/")
    URL url;

    private Page pagina;

    @BeforeAll
    static void abrirNavegador() {
        playwright = Playwright.create();
        navegador = playwright.chromium().launch();
    }

    @AfterAll
    static void fecharNavegador() {
        playwright.close();
    }

    @BeforeEach
    void abrirPagina() {
        pagina = navegador.newPage();
        pagina.navigate(url.toString());
        pagina.waitForLoadState(LoadState.NETWORKIDLE);
    }

    @AfterEach
    void registrarEvidencia(TestInfo teste) {
        String nome = teste.getTestMethod().orElseThrow().getName() + ".png";
        Path destino = Path.of(System.getProperty("build.output.directory", "target"), "evidencias", nome);
        pagina.screenshot(new Page.ScreenshotOptions().setPath(destino).setFullPage(true));
        pagina.close();
    }

    @Test
    void fluxoCompletoDoCadastroAEntrega() {
        prepararRestaurante("Cantina Completa");

        Locator pedido = fazerPedido("Ana", 2, "BEMVINDO10");

        assertThat(pedido).containsText("2x Pizza");
        assertThat(pedido).containsText("Subtotal R$ 60,00 | Entrega R$ 8,00 | Desconto R$ 6,00 | Total R$ 62,00");
        assertThat(status(pedido)).hasText("CRIADO");
        for (String esperado : new String[] {"EM_PREPARO", "EM_ENTREGA", "ENTREGUE"}) {
            clicar(pedido, "Avançar");
            assertThat(status(pedido)).hasText(esperado);
        }
    }

    @Test
    void cancelaPedidoENaoPermiteAvancar() {
        prepararRestaurante("Cantina Cancelamento");
        Locator pedido = fazerPedido("Bruno", 1, "");

        clicar(pedido, "Cancelar");
        assertThat(status(pedido)).hasText("CANCELADO");
        clicar(pedido, "Avançar");

        assertMensagem("Pedido CANCELADO não pode avançar");
        assertThat(status(pedido)).hasText("CANCELADO");
    }

    @Test
    void naoCancelaPedidoQueSaiuParaEntrega() {
        prepararRestaurante("Cantina Entrega");
        Locator pedido = fazerPedido("Carla", 1, "");
        clicar(pedido, "Avançar");
        assertThat(status(pedido)).hasText("EM_PREPARO");
        clicar(pedido, "Avançar");
        assertThat(status(pedido)).hasText("EM_ENTREGA");

        clicar(pedido, "Cancelar");

        assertMensagem("Pedido EM_ENTREGA não pode ser cancelado");
        assertThat(status(pedido)).hasText("EM_ENTREGA");
    }

    @Test
    void recusaCupomInvalidoEPermiteCorrigir() {
        prepararRestaurante("Cantina Cupom");

        enviarPedido("Daniel", 2, "NAOEXISTE");
        assertMensagem("Cupom inválido");
        assertThat(pedidosDe("Daniel")).hasCount(0);

        Locator pedido = fazerPedido("Daniel", 2, "freteGratis");
        assertThat(pedido).containsText("Desconto R$ 8,00 | Total R$ 60,00");
    }

    @Test
    void recusaCupomAbaixoDoValorMinimo() {
        prepararRestaurante("Cantina Minimo");

        enviarPedido("Elisa", 1, "MENOS15");

        assertMensagem("Cupom MENOS15 exige subtotal mínimo de 60.00");
        assertThat(pedidosDe("Elisa")).hasCount(0);
    }

    @Test
    void recusaPedidoSemItens() {
        prepararRestaurante("Cantina Vazia");

        enviarPedido("Fabio", 0, "");

        assertMensagem("O pedido deve ter ao menos um item");
        assertThat(pedidosDe("Fabio")).hasCount(0);
    }

    @Test
    void recusaCadastrosInvalidos() {
        botao("Cadastrar restaurante").click();
        assertMensagem("Nome do restaurante é obrigatório");

        prepararRestaurante("Cantina Validacao");
        pagina.locator("#form-item").getByLabel("Item").fill("Brinde");
        pagina.locator("#form-item").getByLabel("Preço").fill("0");
        botao("Adicionar item").click();

        assertMensagem("Preço deve ser maior que zero");
        assertThat(pagina.locator("#cardapio li")).hasCount(1);
    }

    @Test
    void exibeTextoComHtmlSemInterpretar() {
        prepararRestaurante("Cantina Segura");
        String malicioso = "<img src=x onerror=alert(1)>";

        Locator pedido = fazerPedido(malicioso, 1, "");

        assertThat(pedido).containsText(malicioso);
        assertThat(pagina.locator("img")).hasCount(0);
    }

    private void prepararRestaurante(String nome) {
        pagina.locator("#form-restaurante").getByLabel("Nome").fill(nome);
        pagina.getByLabel("Taxa de entrega").fill("8");
        botao("Cadastrar restaurante").click();
        assertMensagem("Restaurante cadastrado");
        pagina.locator("#form-item").getByLabel("Item").fill("Pizza");
        pagina.locator("#form-item").getByLabel("Preço").fill("30");
        botao("Adicionar item").click();
        assertMensagem("Item adicionado");
        assertThat(pagina.locator("#cardapio li")).containsText("Pizza - R$ 30,00");
    }

    private void enviarPedido(String cliente, int quantidade, String cupom) {
        pagina.locator("#cardapio input").fill(String.valueOf(quantidade));
        pagina.getByLabel("Seu nome").fill(cliente);
        pagina.locator("#form-pedido").getByLabel("Cupom").fill(cupom);
        botao("Fazer pedido").click();
    }

    private Locator fazerPedido(String cliente, int quantidade, String cupom) {
        enviarPedido(cliente, quantidade, cupom);
        Locator pedido = pedidosDe(cliente);
        assertThat(pedido).hasCount(1);
        return pedido;
    }

    private Locator pedidosDe(String cliente) {
        return pagina.locator("#pedidos li[data-cliente='" + cliente + "']");
    }

    private Locator status(Locator pedido) {
        return pedido.locator("strong");
    }

    private Locator botao(String nome) {
        return pagina.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(nome).setExact(true));
    }

    private void clicar(Locator pedido, String nome) {
        pedido.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(nome)).click();
    }

    private void assertMensagem(String texto) {
        assertThat(pagina.getByRole(AriaRole.STATUS)).hasText(texto);
    }
}
