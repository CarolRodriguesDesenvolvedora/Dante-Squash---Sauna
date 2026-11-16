package model.bo.servicos;

public final class CalculoMensalidade {
    private CalculoMensalidade() {
    }

    public static double calcular(boolean jogo, double valorMensalidade,
            double valorAula, int numeroClientes, int ocorrencias) {
        if (jogo) {
            if (numeroClientes <= 0) {
                throw new IllegalArgumentException("A reserva deve ter ao menos um cliente.");
            }
            return valorMensalidade / numeroClientes;
        }
        if (ocorrencias < 0) {
            throw new IllegalArgumentException("O número de ocorrências não pode ser negativo.");
        }
        return valorAula * ocorrencias;
    }
}
