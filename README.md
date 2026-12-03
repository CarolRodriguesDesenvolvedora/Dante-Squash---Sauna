# Dante Squash & Sauna

Sistema desktop para gerenciamento das atividades de um estabelecimento de squash e sauna. O projeto utiliza Java, interface gráfica Swing e banco de dados PostgreSQL, com persistência via JDBC.

## Funcionalidades

O código do projeto está organizado para apoiar as seguintes operações:

- Cadastro e consulta de clientes e produtos;
- Registro de consumo e pagamentos;
- Controle de utilização da sauna;
- Gerenciamento de horários e reservas de squash;
- Geração e acompanhamento de mensalidades;
- Consulta de ficha de clientes;
- Controle de fluxo de caixa e resumo mensal;
- Rotinas de conexão, criação de esquema, backup e restauração do banco de dados.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 8 (compatibilidade de compilação) | Linguagem de desenvolvimento |
| Swing | Interface gráfica desktop |
| PostgreSQL | Banco de dados relacional |
| JDBC | Comunicação com o banco de dados |
| Maven | Gerenciamento de dependências e build |
| JUnit 5 e Mockito | Testes automatizados |
| Testcontainers | Testes de integração com PostgreSQL em container |
| ArchUnit | Verificação das regras de arquitetura |
| AssertJ Swing | Testes da interface gráfica |
| Cucumber / Gherkin | Especificação e execução de cenários BDD |
| JaCoCo | Relatório de cobertura de testes |

## Organização do projeto

A aplicação segue uma separação em camadas inspirada no padrão MVC:

```text
Dante-Squash---Sauna/
├── docs/                 # Documentação técnica e estratégia/resultados dos testes
├── lib/                  # Bibliotecas incluídas no repositório
├── src/
│   ├── controller/       # Controladores e coordenação das ações da aplicação
│   ├── database/         # Conexão, transações e operações de infraestrutura do banco
│   ├── model/
│   │   ├── dao/          # Objetos de acesso a dados
│   │   └── entidades/    # Entidades, objetos de valor e regras do domínio
│   ├── resources/        # Recursos utilizados pela aplicação
│   ├── util/             # Classes utilitárias
│   └── view/
│       ├── componentes/  # Componentes gráficos reutilizáveis
│       └── telas/        # Telas da aplicação
├── test/
│   ├── java/             # Testes automatizados e definições de passos BDD
│   └── resources/
│       └── features/     # Cenários escritos em Gherkin
├── pom.xml               # Configuração Maven
└── .gitignore
```

### Responsabilidade das camadas

- **Model:** concentra as entidades do domínio e o acesso aos dados por meio dos DAOs.
- **View:** contém as telas e os componentes Swing responsáveis pela apresentação e interação com o usuário.
- **Controller:** recebe e coordena as ações da interface, acionando as operações necessárias do sistema.
- **Database:** reúne a infraestrutura de conexão, consultas, esquema e controle transacional.
- **Util:** disponibiliza funcionalidades auxiliares compartilhadas.

A separação busca reduzir o acoplamento entre apresentação, regras de negócio e persistência. As regras arquiteturais são verificadas por testes automatizados.

## Pré-requisitos

Para compilar o projeto e executar os testes, tenha instalado:

- JDK 8 ou superior compatível com a configuração do projeto (o Maven está configurado para compilar com `release 8`);
- Apache Maven;
- PostgreSQL para executar a aplicação com banco de dados;
- Docker Desktop ou Docker Engine ativo para os testes de integração com Testcontainers;
- Ambiente gráfico disponível para os testes automatizados que interagem com as telas Swing.

## Como obter o projeto

Clone o repositório:

```bash
git clone https://github.com/CarolRodriguesDesenvolvedora/Dante-Squash---Sauna.git
cd Dante-Squash---Sauna
```

## Compilação e testes

Na pasta que contém o arquivo `pom.xml`, execute:

```bash
mvn clean test
```

O comando compila o projeto e executa a suíte automatizada configurada no Maven. Os testes incluem verificações de regras de negócio, arquitetura, integração com PostgreSQL, interface gráfica e cenários BDD.

O projeto utiliza Testcontainers para criar ambientes PostgreSQL descartáveis durante os testes de integração. Portanto, mantenha o Docker em execução antes de iniciar a suíte completa.

### Relatórios

Após a execução dos testes, os relatórios são gerados em:

- **JaCoCo:** `target/site/jacoco/index.html`
- **Surefire:** `target/surefire-reports/`
- **Cucumber (BDD):** `target/relatorio-bdd.html` e `target/cucumber-report.json`

## Banco de dados

A aplicação utiliza PostgreSQL e o driver JDBC correspondente está declarado no `pom.xml`.

A configuração de conexão deve apontar para uma instância PostgreSQL acessível, informando host, porta, nome do banco, usuário e senha. Confira a configuração utilizada pelo ambiente antes de executar a aplicação. Não publique credenciais reais no repositório; utilize configurações locais e mantenha senhas fora do controle de versão.

As rotinas de criação do esquema e dos dados iniciais estão disponíveis na aplicação. Os testes de integração utilizam bancos temporários e não devem ser confundidos com a base utilizada no ambiente de execução.

## Documentação adicional

Materiais técnicos complementares estão disponíveis na pasta `docs/`, incluindo:

- `REFATORACAO-ARQUITETURA-CT06.md`: descrição das alterações arquiteturais;
- `PLANO-E-RESULTADOS-TESTES.md`: plano, rastreabilidade e resultados dos testes;
- `TESTES-BDD-CUCUMBER.md`: especificação da suíte BDD e seus cenários.

## Observações

- O projeto está configurado no Maven com `src` como diretório de código-fonte e `test/java` como diretório de testes.
- A execução completa dos testes de interface gráfica requer uma sessão com ambiente gráfico.
- A execução dos testes de integração requer Docker disponível.
