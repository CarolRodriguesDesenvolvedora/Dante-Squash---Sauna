package testes;

import model.bo.cadastros.RegraPagamento;
import model.bo.servicos.CalculoMensalidade;

public final class TesteRegrasFinanceiras {
    private TesteRegrasFinanceiras() {
    }

    public static void main(String[] args) {
        verificar(
                RegraPagamento.calcularDiferenca(150.0, 100.0, 10.0) == 40.0,
                "O pagamento parcial deve manter o saldo de 40.");
        verificar(
                RegraPagamento.pagamentoTotal(
                        RegraPagamento.calcularDiferenca(150.0, 140.0, 10.0)),
                "O pagamento com desconto que cobre o total deve ser classificado como integral.");
        verificar(
                CalculoMensalidade.calcular(true, 200.0, 60.0, 2, 0) == 100.0,
                "A mensalidade de jogo deve ser dividida pelos clientes.");
        verificar(
                CalculoMensalidade.calcular(false, 200.0, 60.0, 1, 4) == 240.0,
                "A mensalidade de aula deve considerar as ocorrências no mês.");
    }

    private static void verificar(boolean resultado, String mensagem) {
        if (!resultado) {
            throw new AssertionError(mensagem);
        }
    }
}
