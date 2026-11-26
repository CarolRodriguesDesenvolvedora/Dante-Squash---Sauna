# Reconstrução do Dante Squash & Sauna — Etapa 1

## Objetivo e fonte

Esta versão usa como referência a Entrega 1, especialmente as seções 3.2 (23 requisitos funcionais), 3.3 (18 regras de negócio), 3.4 (defeitos) e 4 (diagnóstico e refatorações). Como o repositório já contém os fluxos funcionais do sistema legado, a reconstrução parte deles em vez de reescrever telas e operações sem necessidade. O comportamento dos RF-01 a RF-23 e das RN-01 a RN-18 deve ser preservado.

## Metodologia

1. **Reconhecimento:** inventário das pastas e pontos de entrada, incluindo `GuiPrincipal`, os controladores, os BOs, os DAOs e os VOs.
2. **Leitura top-down:** navegação das telas e controladores para identificar ações visíveis ao usuário; rastreamento de cada ação até a regra de negócio e a persistência.
3. **Leitura bottom-up:** conferência dos métodos `validar`, bloqueios de exclusão, cálculos, códigos reservados e restrições SQL contra as regras RN-01 a RN-18.
4. **Rastreabilidade:** associação dos grupos de requisitos aos componentes que os implementam e aos cenários de teste da Entrega 1.
5. **Refatoração incremental:** correção dos defeitos de instalação e transação; extração de cálculos puros; introdução de uma interface injetável no fluxo financeiro crítico; manutenção das assinaturas usadas pelas telas sempre que possível.
6. **Validação:** diagnósticos Java do VS Code e testes executáveis dos cálculos de pagamento e mensalidade. A validação completa dos DAOs depende de uma instância PostgreSQL configurada.

O código gerado ou alterado com apoio de IA foi revisado contra os RF/RN antes da integração. A decisão final sobre regras e alterações permanece com o grupo.

## Requisitos funcionais e rastreabilidade

| Requisitos | Funcionalidades preservadas | Componentes principais |
|---|---|---|
| RF-01–RF-03 | Cadastro de clientes e produtos; configuração de valores e vencimentos | `CoCliente`, `BoCliente`, `DaoCliente`; `CoProduto`, `BoProduto`, `DaoProduto`; `CoValores`, `BoValores` |
| RF-04–RF-06 | Consumos, exclusão de consumo em aberto e pagamentos parciais/totais com desconto | `CoConsumo`, `BoConsumo`, `CoPagamento`, `BoPagamento`, `DaoPagamento` |
| RF-07–RF-12 | Atendimento diário da sauna, consumos, exclusão e pagamento | `CoSauna`, `BoSauna`, `DaoConsumoSauna` |
| RF-13–RF-16 | Reservas, grade, mensalidades e multas de squash | `CoHorarioSquash`, `BoHorarioSquash`, `BoMensalidade`, `DaoMensalidade` |
| RF-17–RF-19 | Ficha do cliente, fluxo diário e resumo mensal | `CoFichaCliente`, `CoFluxoCaixa`, `CoResumoMensal` e respectivos BOs |
| RF-20–RF-23 | Backup, restauração, esquema e consulta genérica | `BoBackupTabelas`, `BoRestaurarTabelas`, `BoEsquemaBD`, `CoConsulta` |

As regras RN-01–RN-08 continuam nos cadastros e consumos; RN-09–RN-10 no fechamento de pagamento; RN-11–RN-13 na geração de mensalidades e multas; RN-14–RN-15 nas reservas; RN-16–RN-18 no atendimento da sauna e nos dados reservados do banco. A validação da data da sauna foi movida do controlador para `BoSauna`, mantendo a restrição de inclusão somente na data corrente.

## Decisões de implementação

- **Transações por operação:** conexões passam a iniciar com autocommit. Operações compostas usam `DaoConsultarBD.inTransaction`, que confirma no sucesso, executa rollback em exceções e restaura o estado da conexão. Assim, uma falha não deixa a conexão compartilhada em uma transação abortada.
- **Instalação do esquema:** criação de tabelas e inserção dos dados padrão são uma única transação. Isso persiste o cliente reservado da sauna e os produtos de saldo, sauna, mensalidade e multas; `DROP TABLE IF EXISTS` permite a primeira execução em banco vazio.
- **Fluxos compostos:** pagamento, registro do cliente da sauna e operações de exclusão/pagamento da sauna agrupam as gravações relacionadas para evitar estados parciais.
- **Separação de camadas:** a regra RN-18 agora é validada em `BoSauna`; o controlador apenas apresenta a mensagem. `BoPagamento` recebe `IPagamentoDAO` por construtor, mantendo o construtor padrão usado pela interface.
- **Cálculos testáveis:** `RegraPagamento` e `CalculoMensalidade` isolam cálculos sem dependência de Swing ou JDBC. Os códigos reservados dos produtos já eram constantes em `VoProduto`; o código reservado do cliente da sauna foi explicitado em `VoCliente`.
- **Compatibilidade:** as telas Swing, o PostgreSQL/JDBC e as operações existentes foram mantidos. `comp.JCalendar` já existe no repositório. O pacote de views de serviços ainda usa o nome legado com acento; sua migração deve ser feita como mudança mecânica separada, incluindo os formulários gerados. Obs.: Durante a criação dos testes automatizados, o pacote de views de serviços foi padronizado para gui.view.servicos, eliminando o diretório legado duplicado e mantendo os arquivos Java e os formulários .form associados.

## Defeitos tratados

| Defeito da Entrega 1 | Tratamento nesta versão |
|---|---|
| D-01 — dados padrão não persistidos | Criação e carga padrão são confirmadas juntas; os registros reservados são mantidos em uma transação. |
| D-02 — transação abortada após erro | Autocommit para operações simples e rollback/restauração para operações compostas. |
| D-03 — `JCalendar` ausente | O componente `src/comp/JCalendar.java` já está presente no repositório. |
| D-04 — exclusão falha em banco vazio | Todas as tabelas são removidas com `DROP TABLE IF EXISTS`. |

## Verificação e ferramentas

- **IA:** Copilot SDK no VS Code, para leitura assistida, implementação e revisão dos pontos de mudança.
- **IDE/diagnósticos:** Visual Studio Code com suporte Java; os arquivos alterados foram verificados pelos diagnósticos do workspace.
- **Testes executáveis:** `src/testes/TesteRegrasFinanceiras.java` verifica o saldo de um pagamento parcial, a classificação de pagamento integral, a divisão da mensalidade de jogo e o cálculo de aula.
- **Banco:** inicialmente, o projeto não possuía configuração Maven ou dependências para testes de integração. Durante a implementação dos testes automatizados, foram adicionados o Maven e o Testcontainers, permitindo validar a criação do esquema, a persistência dos registros padrão e o rollback de transações em instâncias descartáveis do PostgreSQL.

## Próximos testes recomendados

1. CT-01: validação dos limites de campos e bloqueio de exclusão de cliente com histórico.
2. CT-02/CT-03: pagamentos e cálculos financeiros; parte dos cálculos está coberta pelo teste executável incluído.
3. CT-04/CT-05: criação em banco vazio, dados padrão, rollback e reutilização da conexão.
4. CT-06: isolamento arquitetural entre BO, Swing e JDBC.
5. CT-07/CT-08: restrição de data da sauna e aula com um único cliente.
6. Testes de integração dos RF-13 a RF-23 e dos fluxos de backup/restauração.

**Atualização — 25/11/2026:** Os casos CT-01 a CT-08 foram implementados e validados durante a etapa de testes automatizados. A execução integral resultou em 26 testes aprovados, sem falhas, erros ou testes ignorados. Os resultados detalhados estão disponíveis em `PLANO-E-RESULTADOS-TESTES.md`. A ampliação da cobertura para os demais requisitos funcionais permanece como possibilidade de melhoria futura.