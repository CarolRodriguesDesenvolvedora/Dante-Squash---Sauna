package database;

import java.sql.SQLException;

/**
 * Contrato mínimo de controle transacional (P-01).
 * Permite que a camada de negócio controle commit/rollback sem conhecer
 * a conexão JDBC e permite testar com uma implementação falsa.
 */
public interface I_Transacao {
    public void iniciarTransacao();
    public void commit() throws SQLException;
    public void rollback() throws SQLException;
    public boolean isTransacaoAberta();
}
