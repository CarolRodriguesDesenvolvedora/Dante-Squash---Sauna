/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package database;

import model.entidades.VoConexao;
import java.sql.*;


/**
 *
 * @author felipe.bogo
 */
public class DaoConectarBD implements I_Transacao {

    private VoConexao voConexao;
    private Connection conexao;
    private boolean transacaoAberta;

    private DaoConectarBD(VoConexao voConexao, Connection conexao) {
        this.voConexao = voConexao;
        this.conexao = conexao;
    }

    public DaoConectarBD() throws E_BD, ClassNotFoundException, SQLException {
       this(null, null);
    }

    /** Construtor para testes de integração e conexões gerenciadas externamente. */
    public DaoConectarBD(Connection conexao) {
        this(null, conexao);
        this.conexao = conexao;
    }

    public Connection conectar() throws E_BD, java.lang.ClassNotFoundException, SQLException {
        // pegar configuração padrão
        this.voConexao = new DaoStringConexaoPostgreSQL().getConfiguracaoAlternativa();

        // testa dados da conexão, se não existem gera exceção
        if ((this.getVoConexao() == null) || (this.getVoConexao().getBaseDados() == null) || (this.getVoConexao().getHost() == null) || (this.getVoConexao().getPorta() == null) || (this.getVoConexao().getSenha() == null) || (this.getVoConexao().getSgbd() == null) || (this.getVoConexao().getUsuario() == null)) {
            throw new E_BD("Não foi possível conectar com o SGBD com as" +
                    " informações " + this.getVoConexao());
        }

        // realiza conexão e carrega driver
        DaoStringConexao conexaoConfig = new DaoStringConexaoPostgreSQL();

        // pega configuração da conexao
        String url = conexaoConfig.getStringConexao(this.getVoConexao());

        // carrega o Driver
        Class.forName(this.getVoConexao().getClassDriver());

        // faz a conexao com o SGBD
        conexao = DriverManager.getConnection(url,
                this.getVoConexao().getUsuario(),
                this.getVoConexao().getSenha());
        conexao.setAutoCommit(false);

        // retorna conexao
        return conexao;
    }

    /**
     * marca o início de uma transação controlada pela camada de negócio.
     * enquanto estiver aberta, os DAOs não fazem commit por conta própria
     */
    @Override
    public void iniciarTransacao() {
        this.transacaoAberta = true;
    }

    @Override
    public void commit() throws SQLException {
        try {
            conexao.commit();
        } finally {
            this.transacaoAberta = false;
        }
    }

    @Override
    public void rollback() throws SQLException {
        try {
            conexao.rollback();
        } finally {
            this.transacaoAberta = false;
        }
    }

    @Override
    public boolean isTransacaoAberta() {
        return transacaoAberta;
    }

    public void desConectar() throws SQLException {
        conexao.close();
    }

    public VoConexao getVoConexao() {
        return voConexao;
    }

    public void setVoConexao(VoConexao voConexao) {
        this.voConexao = voConexao;
    }

    public Connection getConexao() {
        return conexao;
    }
    /** Adaptador para a camada de negocio: nao expor retorno java.sql.Connection. */
    public void conectarParaNegocio() {
        ExecucaoBD.executar(() -> { conectar(); return null; });
    }

}
