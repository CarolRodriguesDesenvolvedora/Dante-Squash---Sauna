/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package model.dao;

import database.E_BD;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import database.BoConexao;

/**
 *
 * @author Daniel
 */
public class DaoSquash {
    // atributos
    private BoConexao conexao;
    
    // construtor
    public DaoSquash(BoConexao conexao) {
        this.conexao = conexao;
    }

    /**
     * Realiza uma consulta para pegar os horários e clientes
     * de uma reserva para um dia especifico e uma quadra especifica
     * @return
     * @throws SQLException
     * @throws E_BD
     * @throws ClassNotFoundException 
     */
    public ResultSet obterLista(int dia, String horario, int quadra) throws SQLException, E_BD, ClassNotFoundException {
        // consultar o código
        String sql =  "select c.nome, h.jogo "
                     +" from horariosSquash h inner join clientes c "
                     +" 	on h.codigo_cliente = c.codigo "
                     +" where dia     = ? "
                     +" and   quadra  = ? "
                     +" and   horario = ? "
                     +" group by nome, jogo "
                     +" order by nome, jogo ";

        // obtem objeto
        PreparedStatement ps = this.getConexao().getBd().getStatement(sql);

        // atribui valores
        ps.setInt(1, dia);
        ps.setInt(2, quadra);
        ps.setString(3, horario);

        // executar sql
        ResultSet rs = this.getConexao().getBd().consulta(ps);

        // return, não existe o código
        return rs;
    }    
    
    public BoConexao getConexao() {
        return conexao;
    }

    /** Adaptacao do cursor JDBC ao contrato de leitura de negocio. */
    public model.entidades.Consulta consultaObterLista(int dia, String horario, int quadra) {
        return database.ExecucaoBD.executar(() -> new database.ConsultaJdbc(this.obterLista(dia, horario, quadra)));
    }
}
