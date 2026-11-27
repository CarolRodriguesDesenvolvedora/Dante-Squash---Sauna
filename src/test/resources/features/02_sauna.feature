# language: pt
Funcionalidade: Atendimento e Controle da Sauna
  Como atendente do clube
  Quero registrar frequentadores e consumos na sauna apenas na data corrente
  Para cumprir as regras operacionais e de fechamento diario

  @RF07 @RF08 @RN18
  Cenario: Permitir registro na sauna apenas na data corrente
    Dado que o controle diario da sauna esta ativo
    Quando verifico se a data de hoje e permitida para lancamento na sauna
    Entao a operacao na sauna deve ser permitida
    Quando verifico se a data de ontem e permitida para lancamento na sauna
    Entao a operacao na sauna deve ser bloqueada

  @RF08 @RN17
  Cenario: Identificar o cliente padrao da sauna pelo codigo 0
    Dado que o sistema utiliza o codigo padrao para frequentadores da sauna
    Quando consulto o codigo reservado do cliente sauna
    Entao o codigo deve ser igual a 0
