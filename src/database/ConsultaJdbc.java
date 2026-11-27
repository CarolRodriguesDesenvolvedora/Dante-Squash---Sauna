package database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import model.entidades.Consulta;

/** Adaptador entre cursor JDBC legado e contrato de leitura do dominio. */
public final class ConsultaJdbc implements Consulta {
    private final ResultSet rs;
    public ConsultaJdbc(ResultSet rs) { this.rs = rs; }
    @FunctionalInterface private interface ConsultaSql<T> { T executar() throws SQLException; }
    private <T> T ler(ConsultaSql<T> tarefa) {
        try { return tarefa.executar(); }
        catch (SQLException ex) { throw new FalhaPersistencia(ex); }
    }
    @Override public boolean next() { return ler(() -> rs.next()); }
    @Override public void beforeFirst() { ler(() -> { rs.beforeFirst(); return null; }); }
    @Override public boolean last() { return ler(() -> rs.last()); }
    @Override public int getRow() { return ler(() -> rs.getRow()); }
    @Override public int getColumnCount() { return ler(() -> rs.getMetaData().getColumnCount()); }
    @Override public String getColumnLabel(int coluna) { return ler(() -> rs.getMetaData().getColumnLabel(coluna)); }
    @Override public int getColumnType(int coluna) { return ler(() -> rs.getMetaData().getColumnType(coluna)); }
    @Override public String getString(String coluna) { return ler(() -> rs.getString(coluna)); }
    @Override public String getString(int coluna) { return ler(() -> rs.getString(coluna)); }
    @Override public int getInt(String coluna) { return ler(() -> rs.getInt(coluna)); }
    @Override public int getInt(int coluna) { return ler(() -> rs.getInt(coluna)); }
    @Override public double getDouble(String coluna) { return ler(() -> rs.getDouble(coluna)); }
    @Override public double getDouble(int coluna) { return ler(() -> rs.getDouble(coluna)); }
    @Override public boolean getBoolean(String coluna) { return ler(() -> rs.getBoolean(coluna)); }
    @Override public boolean getBoolean(int coluna) { return ler(() -> rs.getBoolean(coluna)); }
    @Override public Date getDate(int coluna) { return ler(() -> rs.getDate(coluna)); }
}
