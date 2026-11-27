# language: pt
Funcionalidade: Integracao de Produtos em Memoria e Regras Gerais
  Como administrador do sistema
  Quero validar o cadastro de produtos desacoplado do banco de dados
  Para assegurar a independencia da camada de negocio

  @RF02 @RN04
  Cenario: Cadastrar e consultar produto usando repositorio em memoria
    Dado que o repositorio de produtos em memoria esta vazio
    Quando cadastro o produto "Agua Mineral" com codigo 10
    Entao o produto "Agua Mineral" deve estar disponivel na consulta
