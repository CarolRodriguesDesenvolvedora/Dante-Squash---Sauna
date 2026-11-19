package dao.cadastros;

import dao.I_DAO;
import dao.bd.E_BD;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.vo.cadastros.VoProduto;

/**
 * Contrato do DAO de produto (P-02): o BO passa a depender desta interface
 * e não mais da classe concreta, podendo receber um DAO falso nos testes.
 */
public interface I_DaoProduto extends I_DAO {
    public ResultSet obterLista(boolean tudo) throws SQLException, E_BD, ClassNotFoundException;
    public VoProduto getVo();
    public void setVo(VoProduto vo);
}
