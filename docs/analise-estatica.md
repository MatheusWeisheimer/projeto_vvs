# Análise Estática (PMD)

O PMD está integrado ao build: na fase `verify` o relatório é gerado e o build **falha** se houver
algum apontamento. Regras em [`config/pmd-ruleset.xml`](../config/pmd-ruleset.xml); código de
produção e de teste são analisados.

```bash
./mvnw test-compile pmd:pmd@analise-estatica pmd:check@analise-estatica
```

Relatório: `target/reports/pmd.html` (cópia versionada em [`relatorios/pmd.html`](relatorios/pmd.html)).

## Evolução

| Execução | Regras | Apontamentos |
|----------|--------|--------------|
| 1 | `quickstart` | 1 |
| 2 | Todas as categorias Java | 352 ([`relatorios/pmd-inicial.xml`](relatorios/pmd-inicial.xml): 99 em produção, 253 em testes) |
| Final | Todas as categorias, com as decisões abaixo | 0 |

O conjunto `quickstart` apontou apenas o nome `DeliveryIT`, por isso a análise foi ampliada para
todas as categorias (`bestpractices`, `codestyle`, `design`, `errorprone`, `multithreading`,
`performance` e `security`).

## Corrigidos no código

| Regra | Qtde. | Correção |
|-------|-------|----------|
| `AvoidLiteralsInIfCondition` | 1 | Constante `CASAS_DECIMAIS` em `Validacao` |
| `ShortClassName` | 1 | Classe de teste `Api` renomeada para `ClienteApi` |

## Regras reconfiguradas

| Regra | Qtde. | Ajuste e motivo |
|-------|-------|-----------------|
| `ShortVariable` | 19 | Mínimo de 2 caracteres: `id` é um nome claro e consagrado. |
| `ClassNamingConventions` | 1 | Aceita o sufixo `IT`, convenção do Maven Failsafe. |
| `UnitTestShouldIncludeAssert` | 19 | Suprimida só em `componente`: o PMD não reconhece as verificações `then()` do RestAssured. |
| `AvoidDuplicateLiterals` | 18 | Suprimida só nos testes (todos os casos estavam neles): dados literais deixam cada cenário legível. Continua ativa em produção. |

## Justificados

| Regra | Qtde. | Decisão | Motivo |
|-------|-------|---------|--------|
| `MethodArgumentCouldBeFinal` | 116 | Excluída | Preferência de estilo; `final` em todo parâmetro polui o código sem evitar defeito observado. |
| `LocalVariableCouldBeFinal` | 63 | Excluída | Mesmo motivo. |
| `UnitTestAssertionsShouldIncludeMessage` | 49 | Excluída | O JUnit já mostra valor esperado, obtido e linha. |
| `UnitTestContainsTooManyAsserts` | 28 | Excluída | Um cenário pode ter vários efeitos a verificar. |
| `AtLeastOneConstructor` | 17 | Excluída | O construtor padrão é suficiente. |
| `CommentDefaultAccessModifier` | 8 | Excluída | Visibilidade de pacote é a convenção do JUnit 5 e do Quarkus. |
| `DataClass` | 3 | `@SuppressWarnings` nas 3 entidades | Os getters servem à serialização JSON; as regras estão nas próprias classes. |
| `TooManyMethods` | 3 | Excluída | Ocorreu só em classes de teste, com um método por cenário. |
| `TooManyStaticImports` | 3 | Excluída | Imports estáticos de asserts são o uso comum em testes. |
| `OnlyOneReturn` | 1 | Excluída | Retorno antecipado é mais legível. |
| `LawOfDemeter` | 1 | Excluída | Acesso simples a um atributo do `Restaurante` recebido. |
| `LongVariable` | 1 | Excluída | `TAMANHO_MAXIMO_NOME` é descritivo. |

`LoosePackageCoupling` também está excluída: exige uma lista de pacotes e é ignorada pelo PMD sem ela.
