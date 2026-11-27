package model.dao;

import model.dao.I_DAO;
import database.E_BD;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.entidades.VoConsumo;
import model.entidades.VoPagamento;

public interface IPagamentoDAO extends I_DAO {
    VoPagamento getVo();

    void setVo(VoPagamento vo);

    ResultSet obterLista(boolean tudo) throws SQLException, E_BD, ClassNotFoundException;

    double totalPagar() throws SQLException, E_BD, ClassNotFoundException;

    boolean alterarPagoConsumosCliente(double desconto)
            throws SQLException, E_BD, ClassNotFoundException;

    boolean criarConsumoCliente(VoConsumo consumo)
            throws SQLException, E_BD, ClassNotFoundException;
}
