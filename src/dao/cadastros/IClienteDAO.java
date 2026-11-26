package dao.cadastros;

import dao.I_DAO;
import dao.bd.E_BD;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.vo.cadastros.VoCliente;

/** Contrato de persistência usado pela regra de negócio de clientes. */
public interface IClienteDAO extends I_DAO {
    VoCliente getVo();
    void setVo(VoCliente vo);
    ResultSet obterLista(boolean tudo) throws SQLException, E_BD, ClassNotFoundException;
    boolean consultarCodigo() throws SQLException, E_BD, ClassNotFoundException;
    boolean existeChaveEstrangeira() throws SQLException, E_BD, ClassNotFoundException;
}
