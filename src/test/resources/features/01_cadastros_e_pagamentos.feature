# language: pt
Funcionalidade: Cadastros e Pagamentos do Clube
  Como atendente do Dante Squash & Sauna
  Quero validar os limites de cadastro e o calculo de pagamentos parciais e integrais
  Para garantir a integridade financeira e cadastral do sistema

  @RF01 @RN01
  Cenario: Validar limite de 50 caracteres no nome do cliente
    Dado que o sistema possui cadastro de clientes
    Quando valido um nome de cliente com 50 caracteres
    Entao o nome do cliente deve ser aceito
    Quando valido um nome de cliente com 51 caracteres
    Entao o nome do cliente deve ser recusado

  @RF02 @RN05
  Cenario: Impedir alteracao ou exclusao de produtos reservados do sistema
    Dado que o produto possui codigo reservado 0
    Quando verifico se o produto e reservado pelo sistema
    Entao o sistema deve identificar o produto como reservado

  @RF06 @RN09 @RN10
  Cenario: Calcular pagamento parcial com desconto
    Dado que um cliente possui uma divida de 150.00 reais
    Quando realiza um pagamento de 100.00 reais com desconto de 10.00 reais
    Entao o pagamento nao deve ser considerado integral
    E o saldo restante em aberto deve ser de 40.00 reais

  @RF06 @RN09 @RN10
  Cenario: Calcular pagamento integral com desconto
    Dado que um cliente possui uma divida de 150.00 reais
    Quando realiza um pagamento de 140.00 reais com desconto de 10.00 reais
    Entao o pagamento deve ser considerado integral
    E o saldo restante em aberto deve ser de 0.00 reais
