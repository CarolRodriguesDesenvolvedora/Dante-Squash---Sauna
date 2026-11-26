/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package model.bo.bd;

import dao.bd.DaoConectarBD;
import dao.bd.DaoConsultarBD;
import dao.bd.E_BD;
import dao.bd.I_Transacao;
import dao.bd.ExecucaoBD;


/**
 *
 * @author daniel
 */
public class BoConexao {
    private DaoConectarBD conexao;
    private DaoConsultarBD bd;

    public BoConexao() {
    }

    /** Permite usar uma conexão gerenciada externamente, sem abrir outra sessão. */
    public BoConexao(DaoConectarBD conexao) {
        this.conexao = java.util.Objects.requireNonNull(conexao);
        this.bd = new DaoConsultarBD(conexao);
    }

    public void conectar() throws E_BD, ClassNotFoundException{
        // testa se existe conexao
        if (this.getConexao() == null) {
            // cria conexao
            this.setConexao(ExecucaoBD.executar(() -> new DaoConectarBD()));
            
            // cria objeto de consulta
            this.setBd(new DaoConsultarBD(this.getConexao()));

            // conectar
            this.getConexao().conectarParaNegocio();
        }
    }

    public void desconectar() {
        ExecucaoBD.executar(() -> { this.getConexao().desConectar(); return null; });
    }

    public I_Transacao getTransacao() {
        return this.getConexao();
    }

    public DaoConectarBD getConexao() {
        return conexao;
    }

    private void setConexao(DaoConectarBD conexao) {
        this.conexao = conexao;
    }

    public DaoConsultarBD getBd() {
        return bd;
    }

    private void setBd(DaoConsultarBD bd) {
        this.bd = bd;
    }
}
