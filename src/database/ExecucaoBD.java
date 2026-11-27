package database;

/** Fronteira para chamadas a DAOs legados com excecoes verificadas JDBC. */
public final class ExecucaoBD {
    private ExecucaoBD() { }
    @FunctionalInterface public interface Operacao<T> { T executar() throws Exception; }
    public static <T> T executar(Operacao<T> operacao) {
        try { return operacao.executar(); }
        catch (Exception ex) { throw new FalhaPersistencia(ex); }
    }
}
