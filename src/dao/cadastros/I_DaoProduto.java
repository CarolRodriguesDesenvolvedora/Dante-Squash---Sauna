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
    /** Adaptacao para consumidores que nao devem conhecer JDBC. */
    default model.vo.bd.Consulta consultaObterLista() {
        return dao.bd.ExecucaoBD.executar(() -> new dao.bd.ConsultaJdbc(obterLista()));
    }
    default model.vo.bd.Consulta consultaObterLista(boolean tudo) {
        return dao.bd.ExecucaoBD.executar(() -> new dao.bd.ConsultaJdbc(obterLista(tudo)));
    }
}
