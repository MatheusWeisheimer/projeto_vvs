# Delivery de Comida

Sistema de pedidos entre clientes e restaurantes (Java 17, Quarkus, H2 em memória).
Trabalho da disciplina de Verificação e Validação.

- [Plano de teste](docs/plano-de-teste.md)
- [Análise estática](docs/analise-estatica.md)
- [Relatórios e evidências](docs/relatorios/)

## Requisitos

JDK 17 ou superior. A primeira execução precisa de internet (dependências do Maven e navegadores
do Playwright).

## Executar

```bash
./mvnw quarkus:dev
```

Acesse <http://localhost:8080>. Os dados são apagados ao encerrar a aplicação.

## Verificar

| Objetivo | Comando |
|----------|---------|
| Tudo (testes, cobertura, PMD, relatórios) | `./mvnw clean verify` |
| Somente unitários | `./mvnw clean test -Dtest='**/unitario/*Test'` |
| Somente componente | `./mvnw clean test -Dtest='**/componente/*Test'` |
| Somente análise estática | `./mvnw test-compile pmd:pmd@analise-estatica pmd:check@analise-estatica` |

Os testes de sistema rodam no `verify`, contra o JAR empacotado.

## Relatórios

| Relatório | Gerado em | Cópia versionada |
|-----------|-----------|------------------|
| Unitários e componente | `target/reports/surefire.html` | `docs/relatorios/surefire.html` |
| Sistema | `target/reports/failsafe.html` | `docs/relatorios/failsafe.html` |
| Capturas dos testes de sistema | `target/evidencias/` | `docs/relatorios/evidencias/` |
| Cobertura unitária | `target/site/jacoco-unitario/` | `docs/relatorios/jacoco-unitario/` |
| Cobertura de componente | `target/site/jacoco-componente/` | `docs/relatorios/jacoco-componente/` |
| PMD | `target/reports/pmd.html` | `docs/relatorios/pmd.html` |

Para atualizar as cópias após um `verify`:

```bash
cp -r target/reports/. target/evidencias target/site/jacoco-* docs/relatorios/
```

## API

| Método | Caminho | Ação |
|--------|---------|------|
| POST, GET | `/restaurantes` | Cadastrar e listar |
| GET | `/restaurantes/{id}` | Consultar |
| POST, GET | `/restaurantes/{id}/itens` | Cardápio |
| POST, GET | `/pedidos` | Criar e listar |
| GET | `/pedidos/{id}` | Consultar |
| POST | `/pedidos/{id}/avancar` | Avançar status |
| POST | `/pedidos/{id}/cancelar` | Cancelar |

```json
{"restauranteId": 1, "cliente": "Ana", "itens": [{"itemId": 1, "quantidade": 2}], "cupom": "BEMVINDO10"}
```
