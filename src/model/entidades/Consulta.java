package model.entidades;

import java.util.Date;

/** Contrato de leitura independente de JDBC para a camada de negocio. */
public interface Consulta {
    boolean next();
    void beforeFirst();
    boolean last();
    int getRow();
    int getColumnCount();
    String getColumnLabel(int coluna);
    int getColumnType(int coluna);
    String getString(String coluna);
    String getString(int coluna);
    int getInt(String coluna);
    int getInt(int coluna);
    double getDouble(String coluna);
    double getDouble(int coluna);
    boolean getBoolean(String coluna);
    boolean getBoolean(int coluna);
    Date getDate(int coluna);
}
