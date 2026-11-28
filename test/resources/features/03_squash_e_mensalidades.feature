# language: pt
Funcionalidade: Gestao de Horarios de Squash e Mensalidades
  Como gestor do clube
  Quero calcular corretamente mensalidades de jogo e aula e aplicar multas por atraso
  Para manter a cobranca mensal precisa

  @RF15 @RN11
  Cenario: Calcular mensalidade de jogo dividida entre dois jogadores
    Dado que o valor mensal do horario de jogo e 200.00 reais
    Quando calculo a mensalidade individual para uma reserva de jogo
    Entao o valor cobrado do cliente deve ser 100.00 reais

  @RF15 @RN11
  Cenario: Calcular mensalidade de aula conforme quantidade de semanas no mes
    Dado que o valor unitario da aula de squash e 60.00 reais
    Quando calculo a mensalidade de aula em um mes com 4 ocorrencias do dia da semana
    Entao o valor cobrado do cliente deve ser 240.00 reais
    Quando calculo a mensalidade de aula em um mes com 5 ocorrencias do dia da semana
    Entao o valor cobrado do cliente deve ser 300.00 reais

  @RF16 @RN13
  Cenario: Calcular faixas de multa por atraso de mensalidade de jogo
    Dado que uma mensalidade de jogo de 200.00 reais vence no dia 5
    Quando verifico a multa no dia 10 do mesmo mes
    Entao o valor da multa deve ser 10.00 reais
    Quando verifico a multa no dia 20 do mesmo mes
    Entao o valor da multa deve ser 20.00 reais
