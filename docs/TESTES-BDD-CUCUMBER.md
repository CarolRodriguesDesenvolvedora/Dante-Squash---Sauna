# Especificacao Executavel e Testes BDD (Cucumber / Gherkin)

A suite de testes automatizados do projeto **Dante Squash & Sauna** integra testes unitarios, de arquitetura, de integracao com banco de dados real, de interface grafica e cenarios de comportamento (**BDD - Behavior-Driven Development**) via **Apache Maven**, totalizando **36 execucoes automatizadas** (`36/36` aprovadas).

## 1. Arquitetura da Suite Consolidada

| Camada / Tipo de Teste | Ferramenta / Framework | Quantidade | Escopo Validado |
| :--- | :--- | :---: | :--- |
| **Arquitetura** | ArchUnit (`ArquiteturaTest`) | 2 | Isolamento entre camadas GUI, BO, DAO e VO |
| **Unitarios** | JUnit 5 + Mockito (`FluxoPrincipalTest`) | 10 | Regras de negocio, calculos financeiros e validacoes |
| **Integracao (BD)** | Testcontainers + PostgreSQL 16 | 5 | Criacao de esquema, persistencia e transacoes |
| **Interface Grafica** | AssertJ Swing (`InterfaceGraficaTest`) | 2 | Fluxos visuais das telas Swing em execucao real |
| **Refatoracao e Transacoes** | JUnit 5 (`RefatoracaoCamadasTest`, `TransacaoTest`) | 7 | Integridade transacional e desacoplamento |
| **Comportamento (BDD)** | Cucumber + Gherkin (`ExecutarBddTest`) | 10 | Requisitos funcionais (RF) e regras de negocio (RN) |
| **Total Consolidado** | **Maven Surefire + JaCoCo** | **36** | **100% de aprovacao na suite unificada** |

## 2. Estrutura dos Componentes BDD

* **Especificacoes Gherkin (`src/test/resources/features/`):** `01_cadastros_e_pagamentos.feature`, `02_sauna.feature`, `03_squash_e_mensalidades.feature`, `04_relatorios_e_sistema.feature`.
* **Step Definitions (`src/test/java/bdd/steps/DanteBddSteps.java`):** Mapeia as sentencas em portugues (`# language: pt`) diretamente para as classes reais de dominio (`VoCliente`, `VoProduto`, `RegraPagamento`, `BoSauna` e `CalculoMensalidade`).
* **Duble de Persistencia (`src/test/java/bdd/fakes/DaoProdutoEmMemoria.java`):** Implementa `I_DaoProduto` em memoria para validacao isolada de operacoes CRUD.
* **Executor JUnit 5 Platform (`src/test/java/bdd/runner/ExecutarBddTest.java`):** Integra o Cucumber ao ciclo `mvn test` e gera o relatorio visual em `target/relatorio-bdd.html`.

## 3. Cenarios Implementados e Rastreabilidade

1. **`01_cadastros_e_pagamentos.feature`**: Limite de 50 caracteres no nome do cliente (`@RF01`, `@RN01`); bloqueio de produtos reservados (`@RF02`, `@RN05`); calculo de pagamento parcial e integral com desconto (`@RF06`, `@RN09`, `@RN10`).
2. **`02_sauna.feature`**: Restricao de lancamento na sauna apenas na data corrente (`@RF07`, `@RF08`, `@RN18`); cliente padrao da sauna pelo codigo `0` (`@RF08`, `@RN17`).
3. **`03_squash_e_mensalidades.feature`**: Mensalidade de jogo dividida entre dois jogadores e mensalidade de aula por semanas no mes (`@RF15`, `@RN11`); faixas de multa por atraso de 5% e 10% (`@RF16`, `@RN13`).
4. **`04_relatorios_e_sistema.feature`**: Cadastro e consulta de produto usando repositorio em memoria (`@RF02`, `@RN04`).

## 4. Como Executar e Evidencias

Com o Docker Desktop ativo, execute `mvn clean test` para rodar toda a suite unificada (36/36) ou `mvn -Dtest=ExecutarBddTest test` para rodar apenas os cenarios BDD.

* **Relatorio Visual BDD (Cucumber HTML):** `target/relatorio-bdd.html`
* **Relatorio Consolidado de Cobertura (JaCoCo):** `target/site/jacoco/index.html`
