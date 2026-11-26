# Refatoração de arquitetura — CT-06

## Objetivo e rastreabilidade

A seção 5.2, caso **CT-06**, do documento *Trabalho Final — Parte 1* estabelece duas verificações estáticas: (a) `model.bo` não pode depender de Swing, AWT ou JDBC, e (b) classes da View não podem depender diretamente de DAO. O teste `src/test/java/dante/ArquiteturaTest.java` foi **mantido sem relaxar as regras**.

## Alterações realizadas

1. **Contrato de leitura separado do JDBC:** novo `model.vo.bd.Consulta` fornece apenas operações de leitura/cursor (valores, posição e metadados simples). Os BOs retornam/consomem `Consulta` em vez de `java.sql.ResultSet`, inclusive em `I_BO`.
2. **Adaptação na camada de persistência:** `dao.bd.ConsultaJdbc` implementa `Consulta` encapsulando `ResultSet`. Métodos `consultaObterLista*` e afins foram adicionados aos DAOs de cliente, produto, valores, consumo, pagamento, mensalidade, sauna e squash. O contrato `I_DaoProduto` disponibiliza métodos padrão equivalentes, mantendo a possibilidade de injetar DAOs falsos nos testes.
3. **Erros de persistência encapsulados:** `dao.bd.ExecucaoBD` converte exceções verificadas das operações JDBC em `FalhaPersistencia` (não verificada); as classes BO deixam de expor `SQLException` em seus métodos públicos. A infraestrutura JDBC continua localizada em DAO. `UnidadeDeTrabalho` preserva rollback/commit e propagação de erros não verificados.
4. **Apresentação fora do domínio:** `BoHorarioSquash` não conhece mais controller, View ou `JOptionPane`. A decisão de substituir uma reserva ocorre em `CoHorarioSquash` e é passada explicitamente ao BO (`setSubstituirReserva`), válida somente para uma tentativa. Erros do `BoEsquemaBD` são reportados pelo `CoPrincipal` e a exceção `E_BD` não abre mais diálogo.
5. **View sem dependência de DAO:** `GuiMontarJTable` usa `model.vo.bd.TabelasConsulta` em vez de `dao.bd.DaoTabelas`. `GuiPrincipal` não importa nem expõe `dao.bd.E_BD`. `CoConsulta` e demais controllers recebem `Consulta` do BO.
6. **Backup e manutenção:** `DaoBackupTabelas` recebe `Consulta`, sem exigir um `ResultSet` exposto pelos BOs. Mensagens de restauração são mantidas como resultados no BO; seu `main` exibe saída em console, sem Swing embutido.

## Validação efetuada na entrega anterior (histórico)

- **Compilação:** fontes de produção compiladas com OpenJDK **21** e o driver PostgreSQL local, usando `javac` — **aprovada** (99 arquivos `.java` após os novos adaptadores).
- **Inspeção de dependências reais:** `jdeps -verbose:class -filter:none` sobre classes recompiladas — **nenhuma dependência** direta de `model.bo.*` para `javax.swing.*`, `java.awt.*`, `java.sql.*` ou `gui.view.*`; **nenhuma dependência** direta de `gui.view.*` para `dao.*`.
- **Smoke de execução sem banco:** validação de nome (limites), cálculo de pagamento, mensalidade, commit/rollback com fake transacional, regra de consentimento para substituir reserva com DAO fake e leitura de `CachedRowSet` via `ConsultaJdbc` — **aprovado**.
- **Execução de Maven/JUnit/ArchUnit:** **não executada aqui** por ausência do executável Maven e das dependências de teste em cache. Ainda é necessário rodar `mvn clean test` na máquina com Maven. Não considerar testes ignorados como aprovados.
- **Integração PostgreSQL (`CT-04`):** depende de Docker; **não executada** aqui.
- **GUI (`CT-07` e `CT-08`):** continuam explicitamente `@Disabled`, pois exigem fixture Swing/display e desacoplamento de inicialização.

## Execução no Windows com JDK 21 (histórico)

```powershell
java -version
mvn -version
mvn clean test
```

O `mvn clean test` deve validar o `ArquiteturaTest` e também executar os testes `FluxoPrincipalTest`, `TransacaoTest` e `RefatoracaoCamadasTest`. Se o Docker estiver disponível, o Testcontainers executa `PostgresEsquemaTest`. O JaCoCo gera relatório em `target/site/jacoco/index.html`.

## Escopo e pendências

Este pacote corrige **as duas regras CT-06**, além de isolar a confirmação visual das reservas e o feedback de erros de manutenção. **Não equivale a uma migração integral** de todos os BOs para interfaces de repositório/injeção de dependência (proposta P-02), nem a testes E2E completos com PostgreSQL e GUI. Essas melhorias podem ser realizadas de forma incremental e testadas no ambiente com Maven/Docker/desktop gráfico.


**Atualização:** a entrega de complementação implementou CT-07 e CT-08 e ampliou CT-02 a CT-05. As pendências históricas acima não representam o estado do código atual. Consulte `PLANO-E-RESULTADOS-TESTES.md` para o plano, os pré-requisitos obrigatórios e as validações efetivamente realizadas na versão atual.

**Validação final — 25/11/2026:** A execução da suíte completa com Maven, JDK 21 e Docker confirmou a aprovação dos dois testes de arquitetura do CT-06, assim como dos demais testes automatizados. O resultado final foi de 26 testes aprovados, sem falhas, erros ou testes ignorados.