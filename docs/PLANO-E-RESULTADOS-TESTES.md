# Plano e resultados dos testes automatizados — Dante Squash & Sauna

## Escopo e ferramentas

A suíte implementa os casos CT-01 a CT-08 da seção 5.2 do documento Trabalho Final – Parte 1, contemplando fluxo principal, banco de dados, arquitetura e interface gráfica. BDD/Cucumber/Gherkin não faz parte desta implementação. Os oito casos são exemplos rastreáveis dos requisitos; não significam cobertura exaustiva de todos os 23 RF e 18 RN.

- JUnit Jupiter 5.10.2: execução e organização dos testes.
- Mockito 5.12.0: dublês de DAO e transações.
- Testcontainers 1.19.8 + PostgreSQL 16: integração real em bancos descartáveis, sem tocar o banco do aplicativo.
- ArchUnit 1.3.0: restrições de dependência entre camadas (CT-06).
- AssertJ Swing 3.17.1: interação com componentes das telas reais e inspeção dos diálogos.
- JaCoCo 0.8.12: relatório de cobertura em `target/site/jacoco/index.html`.

## Matriz de rastreabilidade

| Caso | Requisitos/regras | Entrada e condições | Resultado esperado / verificação | Classe de teste |
|---|---|---|---|---|
| CT-01 | RF-01, RN-01, RN-02 | Nome com 51 ou 50 caracteres; cliente com histórico (DAO simulado) | Nome acima do limite recusado; limite aceito; exclusão bloqueada sem chamada de exclusão | `FluxoPrincipalTest` (3) |
| CT-02 | RF-06, RN-09, RN-10 | Dívida R$ 150, pago R$ 100, desconto R$ 10; pagamento total R$ 140 com desconto de R$ 10 | Pagamento parcial registrado; consumo anterior quitado; desconto contabilizado; produto 0 com saldo aberto R$ 40, quantidade 1. No pagamento total, não resta saldo. Dublês verificam ordem e argumentos; PostgreSQL verifica persistência | `FluxoPrincipalTest` (4), `FluxoPrincipalIntegracaoTest` (2) |
| CT-03 | RF-15, RF-16, RN-11, RN-12, RN-13 | Reservas de jogo (2 clientes) e aula (1 cliente); mensalidade R$ 200, aula R$ 60. Fevereiro e março de 2026; vencimentos 5, 15, 25 e valores R$ 200, 220, 260 | Jogo R$ 100 por cliente; aula R$ 240 ou R$ 300 conforme calendário. Não duplicar mensalidades. Multa somente para jogo não quitado: R$ 10 na primeira faixa, R$ 20 na segunda; não repetir faixa nem gerar fora do período | `FluxoPrincipalTest` (3), `FluxoPrincipalIntegracaoTest` (3) |
| CT-04 | RF-22, RN-17, D-01, D-04 | PostgreSQL vazio e autocommit desligado; excluir, criar esquema, carregar dados padrão e recriar esquema | 8 tabelas, cliente 0 e produtos 0, 1, -1, -2, -3; visíveis em outra sessão após commit | `PostgresEsquemaTest` (1) |
| CT-05 | RF-01, RF-04, D-02 | Dentro da unidade de trabalho, inserir cliente e provocar FK `fk_consumos` com cliente inexistente; repetir operação válida na mesma sessão | SQLSTATE 23503; rollback real de todas as operações; nenhum consumo inválido; nova operação confirmada e visível em outra sessão | `TransacaoTest` (2), `PostgresEsquemaTest` (1) |
| CT-06 | Arquitetura | Analisar bytecode de `model.bo`, `gui.view` e `dao` | BO sem dependências de Swing, AWT, JDBC ou View; View sem dependência direta de DAO | `ArquiteturaTest` (2) |
| CT-07 | RF-08, RN-16, RN-18 | GuiSauna; selecionar ontem e clicar em Adicionar; selecionar hoje e informar nome, valor configurado R$ 25 | Diálogo de erro na data retroativa e nenhuma gravação. Na data corrente, nome na lista e consumo persistido: cliente 0, produto 1, quantidade 1, valor R$ 25, não pago, data corrente e nome na tabela de sauna | `InterfaceGraficaTest` (1) |
| CT-08 | RF-13, RN-14 | GuiHorariosSquash; selecionar Aula, inserir Ana e Bruno e clicar em Salvar | Ambos aparecem na lista antes da tentativa; diálogo de erro sobre aluno único; nenhuma reserva gravada | `InterfaceGraficaTest` (1) |
| Regressão | CT-06, RN-15 | Consulta JDBC adaptada; substituição de reserva sem/com consentimento | Adaptador mantém dados; reserva exige consentimento explícito e não reutilizável | `RefatoracaoCamadasTest` (3) |

Total: **26 métodos `@Test` em sete classes de teste**. `PostgresFixture` é uma classe de apoio, não um teste adicional. Não há `@Disabled` nem `disabledWithoutDocker=true` na suíte. Ausência de Docker ou ambiente gráfico é erro de pré-requisito, não aprovação silenciosa.

## Alterações de produção e decisões

- Mantidos os testes e as regras de arquitetura da versão anterior. `BoConexao(DaoConectarBD)` permite usar o banco descartável da fixture sem mudar a configuração real do programa.
- `BoPagamento` recebe um DAO e o gerador de sequência de saldo por construtor, preservando o construtor antigo. Passa a usar `RegraPagamento` e a verificar o retorno das operações de quitação e criação de saldo.
- `Data.numeroDiasMes` deixou de retornar sempre 4 e conta as ocorrências reais do dia da semana (segunda = 1). `BoMensalidade` verifica duplicação da faixa de multa correta, permite a segunda faixa após a primeira e propaga falhas de gravação para rollback. `DaoMensalidade` restaura o zero inicial de datas armazenadas como inteiros.
- As telas de sauna e reserva recebem um fornecedor de `VoValores`, mantendo os construtores de produção; nomes estáveis dos componentes permitem localizar botões e campos via AssertJ Swing. O diálogo de nome da sauna recebe título explícito.
- O legado representa o desconto em um lançamento negativo já quitado (produto 0), e não modificando o primeiro consumo, apesar dessa formulação no RN-10. O CT-02 verifica quitação, contabilização do desconto e saldo, preservando a representação de dados existente. Se a equipe exigir a alteração literal do primeiro consumo, essa decisão precisa ser tratada como mudança de regra/persistência e validada separadamente.
- Não foram incluídos testes BDD nem dependências Cucumber.

## Como executar no Windows (JDK 21)

1. Abrir o Docker Desktop em modo Linux containers e esperar o daemon estar disponível. O primeiro uso baixa `postgres:16-alpine` e imagens auxiliares do Testcontainers.
2. Abrir a pasta com `pom.xml` em um terminal PowerShell dentro da sessão gráfica normal do Windows. Manter a tela desbloqueada; não usar mouse ou teclado durante os testes de interface.
3. Para a combinação Testcontainers 1.19.8 e Docker Engine 29.9.3 utilizada na validação, manter o arquivo `src/test/resources/docker-java.properties` com o seguinte conteúdo (configuração necessária no ambiente testado):

```properties
api.version=1.44
```

4. Conferir Java e Docker e executar:

```powershell
java -version
mvn -version
docker info
mvn clean test
```

O resultado esperado para a suíte integral é `Tests run: 26, Failures: 0, Errors: 0, Skipped: 0` e `BUILD SUCCESS`. Esse critério foi atingido na execução integral de 25/11/2026, descrita na seção de resultados abaixo. Os testes Swing podem abrir diálogos e mover o mouse automaticamente. Os testes PostgreSQL criam e descartam containers próprios. Não é necessário configurar um banco local.

Em Linux com Docker e Xvfb: `xvfb-run -a mvn clean test`. Em CI, manter execução não paralela da GUI.

Execuções por categoria (diagnóstico, não substituem a execução completa):

```powershell
mvn '-Dtest=FluxoPrincipalTest,TransacaoTest,ArquiteturaTest,RefatoracaoCamadasTest' test
mvn '-Dtest=PostgresEsquemaTest,FluxoPrincipalIntegracaoTest' test
mvn '-Dtest=InterfaceGraficaTest' test
```

## Evidências e registro de resultados

### Validações preliminares durante a preparação da suíte

| Verificação | Resultado efetivo |
|---|---|
| Compilação das 99 fontes de produção com OpenJDK 21 (`javac --release 8`, driver PostgreSQL fornecido) | Aprovada |
| Inspeção `jdeps` das classes compiladas | Nenhuma dependência proibida pelas duas regras CT-06 |
| Smoke de calendário (4 e 5 segundas), pagamento parcial com DAO fake, diálogos reais de sauna retroativa e aula com dois alunos, via Xvfb e Swing | Aprovado; não substitui JUnit/Mockito/AssertJ Swing/Testcontainers |
| Execução integral Maven, compilação dos testes com suas dependências reais, execução Testcontainers, AssertJ Swing e JaCoCo | Não realizada no ambiente de preparação; posteriormente executada com sucesso no Windows do integrante responsável (ver resultados finais abaixo) |

### Resultado final da execução integral

- Data e hora de conclusão: 25/11/2026, às 21:55:26 (UTC−03:00).
- Ambiente: Windows 11, JDK 21, Apache Maven, Maven Surefire 3.2.5, Docker Desktop com Docker Engine 29.9.3 e PostgreSQL 16 em containers descartáveis.
- Configuração de compatibilidade: `src/test/resources/docker-java.properties` com `api.version=1.44`.
- Comando: `mvn clean test`.
- Total de testes: **26**; aprovados: **26**; falhas: **0**; erros: **0**; ignorados: **0**.
- Taxa de aprovação: **100%**.
- Resultado do build: **BUILD SUCCESS**.
- Tempo total do Maven: **23,364 segundos** (inclui compilação, execução dos testes e geração do relatório JaCoCo).

#### Resultados por classe de teste

| Classe | Executados | Aprovados | Falhas | Erros | Ignorados | Tempo (s) |
|---|---:|---:|---:|---:|---:|---:|
| `ArquiteturaTest` | 2 | 2 | 0 | 0 | 0 | 1,871 |
| `FluxoPrincipalIntegracaoTest` | 5 | 5 | 0 | 0 | 0 | 3,292 |
| `FluxoPrincipalTest` | 10 | 10 | 0 | 0 | 0 | 1,011 |
| `InterfaceGraficaTest` | 2 | 2 | 0 | 0 | 0 | 9,402 |
| `PostgresEsquemaTest` | 2 | 2 | 0 | 0 | 0 | 1,566 |
| `RefatoracaoCamadasTest` | 3 | 3 | 0 | 0 | 0 | 0,332 |
| `TransacaoTest` | 2 | 2 | 0 | 0 | 0 | 0,039 |
| **Total** | **26** | **26** | **0** | **0** | **0** | — |

Os tempos individuais correspondem aos tempos de cada classe informados pelo Surefire; o tempo total do Maven inclui outras etapas do build.

#### Resultado por caso planejado

| Caso | Categoria | Resultado |
|---|---|---|
| CT-01 | Fluxo principal — clientes | Aprovado |
| CT-02 | Fluxo principal — pagamentos | Aprovado |
| CT-03 | Fluxo principal — mensalidades e multas | Aprovado |
| CT-04 | Banco de dados — esquema e carga inicial | Aprovado |
| CT-05 | Banco de dados — transações e rollback | Aprovado |
| CT-06 | Arquitetura de software | Aprovado |
| CT-07 | Interface gráfica — sauna | Aprovado |
| CT-08 | Interface gráfica — reservas de squash | Aprovado |
| Regressão | Refatorações de camadas e regras de negócio | Aprovado |

#### Evidência da execução

Trecho do log da execução de 25/11/2026 (linhas relevantes):

```text
[INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- jacoco:0.8.12:report (report) @ dante-squash-sauna ---
[INFO] Analyzed bundle 'dante-squash-sauna' with 199 classes
[INFO] BUILD SUCCESS
[INFO] Total time:  23.364 s
[INFO] Finished at: 2026-11-25T21:55:26-03:00
```

### Cobertura de código — JaCoCo

O JaCoCo 0.8.12 gerou o relatório após a execução dos testes, analisando 199 classes compiladas. Os números abaixo foram extraídos do relatório HTML apresentado pelo integrante responsável; os percentuais com uma casa decimal foram calculados a partir das contagens de elementos cobertos e totais.

| Indicador | Cobertos | Não cobertos | Total | Cobertura |
|---|---:|---:|---:|---:|
| Instruções | 7.337 | 26.813 | 34.150 | 21,5% |
| Ramificações condicionais (branches) | 163 | 839 | 1.002 | 16,3% |
| Linhas de código | 1.727 | 5.914 | 7.641 | 22,6% |
| Métodos | 367 | 1.116 | 1.483 | 24,7% |
| Classes | 77 | 122 | 199 | 38,7% |

#### Cobertura das camadas BO e DAO

| Pacote | Instruções (JaCoCo) | Branches (JaCoCo) | Linhas cobertas / total | Cobertura de linhas |
|---|---:|---:|---:|---:|
| `model.bo.cadastros` | 20% | 15% | 129 / 575 | 22,4% |
| `model.bo.servicos` | 45% | 60% | 203 / 436 | 46,6% |
| `model.bo.bd` | 7% | 7% | 27 / 252 | 10,7% |
| `dao.bd` | 24% | 3% | 138 / 464 | 29,7% |
| `dao.cadastros` | 29% | 15% | 120 / 375 | 32,0% |
| `dao.servicos` | 28% | 33% | 97 / 327 | 29,7% |
| **BO (conjunto dos três pacotes)** | — | — | **359 / 1.263** | **28,4%** |
| **DAO (conjunto dos três pacotes)** | — | — | **355 / 1.166** | **30,4%** |

Os percentuais de instruções e branches por pacote são os valores inteiros exibidos pelo JaCoCo. A captura disponibilizada não contém as contagens de instruções e branches por pacote; por isso, não foi calculada a cobertura agregada desses indicadores para BO e DAO. As coberturas agregadas de linhas foram calculadas pela soma das contagens, não pela média dos percentuais dos pacotes.

A camada `model.bo.servicos` apresentou 45% de cobertura de instruções e 60% de branches, refletindo a priorização dos fluxos de pagamentos, mensalidades e multas. A cobertura global ainda é limitada: 100% de aprovação dos testes não significa 100% de cobertura do código ou dos requisitos.

### Defeitos encontrados, correções e dificuldades

| Problema identificado | Correção aplicada | Resultado observado |
|---|---|---|
| Incompatibilidade do JDK 25 com Byte Buddy 1.14.15 e JaCoCo 0.8.12 | Utilização do JDK 21 e correção de `JAVA_HOME` e da prioridade do `PATH` | Testes executados sem os erros de versão do Java |
| 102 ocorrências de dependências proibidas na camada BO e 4 na camada View | Encapsulamento das consultas JDBC, remoção das dependências diretas de Swing/AWT e desacoplamento de View e DAO | As duas regras do `ArquiteturaTest` passaram na execução final |
| Criação do esquema em banco vazio e persistência da carga padrão (D-01/D-04) | Exclusão condicional das tabelas e confirmação da carga inicial por commit | CT-04 aprovado em PostgreSQL descartável |
| Falha SQL comprometendo operações seguintes (D-02) | Controle transacional com rollback em caso de falha e commit no sucesso | CT-05 aprovado, incluindo violação real de chave estrangeira |
| Contagem fixa de quatro aulas mensais e problemas na geração de multas | Contagem conforme calendário, ajuste das faixas de multa, verificação de duplicidade e propagação de falhas | CT-03 aprovado |
| Falta de ambiente Docker e incompatibilidade de comunicação entre Docker Engine 29.9.3 e Testcontainers 1.19.8 | Instalação/inicialização do Docker Desktop e configuração de `api.version=1.44` em `src/test/resources/docker-java.properties` | Testes de integração e interface executados sem erros ou testes ignorados |
| Acoplamento das telas Swing às dependências de produção | Adaptação dos construtores e identificação dos componentes para o AssertJ Swing | CT-07 e CT-08 aprovados |
| Diretório legado duplicado de telas de serviços | Padronização do pacote para `gui.view.servicos` | Projeto compilado e testes aprovados |

A execução final ainda apresentou avisos sobre a compatibilidade futura do Java 8, operações genéricas não verificadas, ausência de implementação de logging SLF4J e carregamento dinâmico do agente Byte Buddy. Esses avisos não impediram a compilação nem a aprovação da suíte.

### Limitações e conclusão

A execução integral confirmou a aprovação dos 26 testes automatizados, incluindo os oito casos CT-01 a CT-08 e os testes de regressão. A suíte contempla as quatro categorias de testes previstas na documentação. Contudo, a cobertura não é exaustiva dos 23 requisitos funcionais e 18 regras de negócio; a ampliação dos testes constitui trabalho futuro. Mantém-se a ressalva sobre a representação do desconto na RN-10, descrita na seção de decisões de implementação.

Os resultados são referentes à versão dos testes automatizados validada em 25/11/2026, antes da integração com os cenários BDD. Não incluem testes Cucumber/Gherkin. Recomenda-se repetir a suíte após a integração das contribuições do grupo.

Os relatórios gerados ficam em `target/surefire-reports/` (`TEST-*.xml` e `.txt`) e `target/site/jacoco/index.html`. O log do Maven e a captura de tela do JaCoCo fornecidos pelo integrante responsável são as evidências da execução e também constam no relatório técnico da Entrega 2. Se necessário, o relatório de cobertura pode ser regenerado com `mvn jacoco:report` após a execução da suíte.
