package model.bo.cadastros;

public final class RegraPagamento {
    private RegraPagamento() {
    }

    public static double calcularDiferenca(double total, double pago, double desconto) {
        return total - pago - desconto;
    }

    public static boolean pagamentoTotal(double diferenca) {
        return diferenca == 0;
    }
}
