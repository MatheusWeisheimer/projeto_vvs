# Plano de Teste: Delivery de Comida

## 1. Sistema sob teste

Aplicação Quarkus (Java 17) para pedidos entre clientes e restaurantes, com API REST, página web
e banco H2 em memória. Camadas: `api` (HTTP), `servico` (casos de uso), `dominio` (regras) e
`repositorio` (persistência).

### Regras de negócio

| ID | Regra |
|----|-------|
| RN01 | Nomes (restaurante, item, cliente) são obrigatórios e têm no máximo 100 caracteres. |
| RN02 | Valores têm de 0 a 10.000,00, com até duas casas decimais; o preço de um item deve ser maior que zero. |
| RN03 | Um pedido tem ao menos um item, todos do restaurante escolhido, com quantidade inteira de 1 a 99. |
| RN04 | Total = subtotal + taxa de entrega − desconto. |
| RN05 | Cupons: `BEMVINDO10` (10% do subtotal), `MENOS15` (R$ 15,00 a partir de R$ 60,00) e `FRETEGRATIS` (isenta a entrega a partir de R$ 40,00). |
| RN06 | Status: CRIADO → EM_PREPARO → EM_ENTREGA → ENTREGUE. |
| RN07 | O cancelamento só é permitido em CRIADO ou EM_PREPARO. ENTREGUE e CANCELADO são finais. |

Erros são respondidos com 400 (dado inválido), 404 (não encontrado) ou 409 (transição não permitida).

## 2. Escopo

**Será testado**

- Cadastro e consulta de restaurantes e cardápios.
- Criação de pedidos, cálculo de valores e aplicação de cupons.
- Acompanhamento e cancelamento de pedidos.
- Contratos da API REST (códigos HTTP e corpo JSON) e persistência.
- Fluxos do usuário pela página web.

**Não será testado**

- Autenticação e autorização (o sistema não possui).
- Pagamento e integrações externas (não existem).
- Carga, desempenho e segurança aprofundada (há apenas um caso de texto com HTML e um de entrada
  maliciosa no cupom).
- Concorrência sobre o mesmo pedido.
- Navegadores além do Chromium e layout em dispositivos móveis.
- Durabilidade dos dados (o banco é em memória).

## 3. Estratégia

| Nível | O que valida | Ferramentas | Local |
|-------|--------------|-------------|-------|
| Estático | Código de produção e de teste, sem execução | PMD | `config/pmd-ruleset.xml` |
| Unitário | Classes de domínio e serviços, isolados; repositórios e dependências simulados | JUnit 5, Mockito, JaCoCo | `src/test/java/.../unitario` |
| Componente | API REST e repositórios com Quarkus e H2 reais | `@QuarkusTest`, RestAssured | `src/test/java/.../componente` |
| Sistema | Aplicação empacotada (JAR), usada pelo navegador | `@QuarkusIntegrationTest`, Playwright | `src/test/java/.../sistema` |

### Técnicas de projeto de casos de teste

| Técnica | Aplicação |
|---------|-----------|
| Particionamento de equivalência | Entradas válidas, vazias, ausentes, de tipo errado e malformadas |
| Análise de valor limite | Quantidade (0, 1, 99, 100), nome (100, 101), valores (−0,01, 0, 10.000,00, 10.000,01), mínimos dos cupons (39,99/40,00 e 59,99/60,00) |
| Tabela de decisão | Cupom informado × subtotal mínimo × desconto |
| Transição de estados | Transições válidas e inválidas de `StatusPedido` |

### Rastreabilidade

| Regra | Unitário | Componente | Sistema |
|-------|----------|------------|---------|
| RN01 | `RestauranteTest`, `ItemCardapioTest`, `PedidoTest` | `RestauranteApiTest` | `recusaCadastrosInvalidos` |
| RN02 | `RestauranteTest`, `ItemCardapioTest` | `RestauranteApiTest` | `recusaCadastrosInvalidos` |
| RN03 | `ItemPedidoTest`, `PedidoTest`, `PedidoServiceTest` | `PedidoApiTest` | `recusaPedidoSemItens` |
| RN04 | `PedidoTest`, `PedidoServiceTest` | `PedidoApiTest`, `PedidoRepositoryTest` | `fluxoCompletoDoCadastroAEntrega` |
| RN05 | `CupomTest`, `PedidoTest` | `PedidoApiTest` | `recusaCupomInvalidoEPermiteCorrigir`, `recusaCupomAbaixoDoValorMinimo` |
| RN06 | `StatusPedidoTest`, `PedidoTest` | `PedidoApiTest` | `fluxoCompletoDoCadastroAEntrega` |
| RN07 | `StatusPedidoTest`, `PedidoTest` | `PedidoApiTest` | `cancelaPedidoENaoPermiteAvancar`, `naoCancelaPedidoQueSaiuParaEntrega` |

## 4. Critérios de entrada e saída

**Entrada** (os testes começam quando):

- as regras de negócio da seção 1 estão definidas;
- o projeto compila;
- o ambiente da seção 6 está disponível.

**Saída** (os testes são considerados concluídos quando):

- `./mvnw clean verify` termina com sucesso;
- todos os testes passam, sem testes ignorados;
- os testes unitários cobrem ao menos 90% das linhas e 85% dos desvios de `dominio` e `servico`
  (verificado pelo build);
- o PMD não apresenta apontamentos sem correção ou justificativa;
- todas as regras de negócio têm testes nos três níveis;
- não há defeitos conhecidos em aberto.

**Suspensão:** a execução é interrompida se o build não compilar; é retomada após a correção.

## 5. Riscos e mitigação

| Risco | Impacto | Mitigação |
|-------|---------|-----------|
| Erro no cálculo de valores ou cupons | Alto | `BigDecimal` com duas casas; testes de valor limite |
| Transição de status indevida | Alto | Regras centralizadas em `StatusPedido`; testes de todas as situações de cancelamento |
| Entrada inválida gerar erro 500 ou dado incorreto | Médio | Validação no domínio; testes negativos na API |
| Testes de sistema instáveis | Médio | Esperas automáticas do Playwright; dados exclusivos por teste |
| Interferência entre testes pelo banco compartilhado | Médio | Cada teste cria seus dados; `@TestTransaction` nos testes de repositório |
| Navegador do Playwright indisponível (primeira execução exige internet) | Médio | Documentado no README; evidências versionadas em `docs/relatorios` |
| Prazo curto | Médio | Priorizar domínio, depois API, depois interface |

## 6. Ambiente e ferramentas

| Item | Versão |
|------|--------|
| Linguagem | Java 17 (`maven.compiler.release`); execução registrada com JDK 25 |
| Framework | Quarkus 3.40.1.2 |
| Build | Maven 3.9 (wrapper incluído) |
| Banco de dados | H2 em memória |
| Testes | JUnit 5, Mockito, RestAssured (versões do BOM do Quarkus) |
| Testes de sistema | Playwright para Java 1.65.1, Chromium |
| Análise estática | PMD 7.17.0 (maven-pmd-plugin 3.28.0) |
| Cobertura | JaCoCo 0.8.16 e extensão `quarkus-jacoco` |
| Sistema operacional | Linux |

## 7. Resultados

Execução de 27/11/2026: **124 testes, nenhuma falha** (72 unitários, 44 de componente, 8 de sistema).
Relatórios em [`relatorios/`](relatorios/) e análise estática em [`analise-estatica.md`](analise-estatica.md).

| Cobertura (`dominio` + `servico`) | Linhas | Desvios |
|-----------------------------------|--------|---------|
| Testes unitários | 91,9% | 100% |
| Testes de componente | 99,4% | 94,6% |

Os testes de componente cobrem 99,5% das linhas de toda a aplicação. A cobertura unitária global é de
73,8% porque `api` e `repositorio` são exercitados no nível de componente.

### Defeitos encontrados

| ID | Descrição | Detectado por | Situação |
|----|-----------|---------------|----------|
| D01 | A API aceitava quantidade fracionada (`1.9`) e a truncava para 1, criando o pedido com valor diferente do solicitado (viola RN03). | `PedidoApiTest.rejeitaQuantidadeFracionada` | Corrigido em `JsonConfig`; a API responde 400 |
