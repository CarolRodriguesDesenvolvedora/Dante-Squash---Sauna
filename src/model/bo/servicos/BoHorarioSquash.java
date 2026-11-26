/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package model.bo.servicos;

import dao.bd.E_BD;
import dao.servicos.DaoHorariosSquash;

import model.vo.bd.Consulta;

import java.util.ArrayList;

import model.bo.bd.BoConexao;
import model.bo.cadastros.BoCliente;
import model.vo.cadastros.VoCliente;
import model.vo.servicos.VoHorarioSquash;

/**
 *
 * @author Daniel
 */
public class BoHorarioSquash implements model.bo.I_BO {
    // atributos

    private VoHorarioSquash vo;
    private BoConexao conexao;
    private String erro;
    private DaoHorariosSquash dao;
    private boolean substituirReserva;

    // construtor
    public BoHorarioSquash(VoHorarioSquash vo, BoConexao conexao) {
        this.vo = vo;
        this.conexao = conexao;
        this.erro = "";
        this.dao = new DaoHorariosSquash(vo, conexao);
        this.substituirReserva = false;
    }

    /** Injeção de persistência para testes de substituição de reservas. */
    public BoHorarioSquash(VoHorarioSquash vo, BoConexao conexao, DaoHorariosSquash dao) {
        this.vo = vo;
        this.conexao = conexao;
        this.dao = dao;
        this.erro = "";
        this.substituirReserva = false;
    }

    /** Verifica sobreposicao sem abrir qualquer janela Swing. */
    public boolean existeReserva() {
        try {
            this.getDao().setVo(this.getVo());
            return this.getDao().existeCodigo();
        } catch (Exception ex) {
            this.setErro("Nao foi possivel verificar a reserva existente: " + ex.getMessage());
            return false;
        }
    }

    public void setSubstituirReserva(boolean substituirReserva) {
        this.substituirReserva = substituirReserva;
    }

    /**
     * *
     * obter lista de clientes
     */
    public ArrayList<VoCliente> obterListaClientes() {
        // cria objeto
        BoCliente boCliente = new BoCliente(null, this.getConexao());

        // obter lista de clientes
        Consulta rs = boCliente.obterLista();

        // declara lista
        ArrayList<VoCliente> clientes = null;
        
        try {
            // cria objeto vazio da lista de clientes
            clientes = new ArrayList<>();

            // copia para a lista de clientes
            while (rs.next()) {
                // cria vo
                VoCliente voAux = new VoCliente(rs.getInt("codigo"), rs.getString("nome"));

                // adiciona na coleção        
                clientes.add(voAux);
            }
        } catch (Exception ex) {
            this.setErro("Não foi possível obter a lista de clientes!" + ex.toString());
            return null;
        }

        // return
        return clientes;
    }

    /**
     *
     * @return
     */
    @Override
    public boolean salvar() {
        // valida os campos necessários
        if (!this.validar()) {
            this.substituirReserva = false;
            return false;
        }

        try {
            // set vo
            this.getDao().setVo(this.getVo());

            // inicialmente vai excluir todas as informações de uma reserva, se 
            // existir
            if (this.getDao().existeCodigo()) {

                // A confirmacao de substituicao pertence ao Controller, nunca ao BO.
                if (!substituirReserva) {
                    this.setErro("Ja existe reserva para este horario; confirmacao necessaria.");
                    return false;
                }

                // exclui a reserva toda
                if (!this.getDao().excluir()) {
                    this.setErro("Houve um erro ao excluir as informações "
                            + "da reserva de squash no banco de dados");
                    return false;
                }
            }

            // percorre a lista e faz um salvamento para cada cliente
            for (VoCliente voAux : this.getVo().getClientes()) {
                // seta o código do cliente
                this.getVo().setCodigo_cliente(voAux.getCodigo());

                // set vo
                this.getDao().setVo(this.getVo());

                // salva cada um dos clientes da reserva
                if (!this.getDao().salvar(true)) {
                    this.setErro("Houve um erro ao salvar as informações da reserva de um cliente no banco de dados");
                    return false;
                }
            }
        } catch (Exception ex) {
            this.setErro("Houve um erro ao salvar as informações da reserva de um cliente "
                    + "no banco de dados\n" + ex.toString());
            return false;
        } finally {
            // Uma confirmação só pode valer para uma tentativa de salvamento.
            substituirReserva = false;
        }

        return true;
        
    }

    /**
     *
     * @return
     */
    @Override
    public boolean excluir() {
        try {
            // set vo
            this.getDao().setVo(this.getVo());

            // excluir
            if (!this.getDao().excluir()) {
                this.setErro("Houve um erro ao excluir uma reserva de um cliente do banco de dados");
                return false;
            }
        } catch (Exception ex) {
            this.setErro("Houve um erro ao excluir uma reserva de um cliente do banco de dados\n" + ex.getMessage());
            return false;
        }

        // return, tudo ocorreu normal
        return true;
    }

    /**
     * *
     *
     * @param codigo
     * @return
     */
    @Override
    public boolean consultarCodigo(int codigo) {
        // consultar
        try {
            this.getDao().setVo(this.getVo());
            if (!this.getDao().consultarCodigo()) {
                this.setErro("Erro ao consultar uma reserva de um cliente do banco de dados!");
                return false;
            }
        } catch (Exception ex) {
            this.setErro("Houve um erro ao consultar a reserva de um cliente do banco de dados\n" + ex.getMessage());
            return false;
        }

        // setar vo
        this.setVo(this.getDao().getVo());

        // retorno
        return true;
    }

    /**
     *
     * @return
     */
    @Override
    public Consulta obterLista() {
        // consultar
        Consulta resultado;
        try {
            this.getDao().setVo(this.getVo());
            resultado = this.getDao().consultaObterLista();
        } catch (Exception ex) {
            this.setErro("Houve um erro ao consultar um cliente do banco de dados\n" + ex.getMessage());
            return null;
        }

        // return, tudo ocorreu normal
        return resultado;
    }

    /**
     * usado para backup
     *
     * @return
     */
    public Consulta obterLista(boolean tudo) {
        // consultar
        Consulta resultado;
        try {
            resultado = this.getDao().consultaObterLista(tudo);
        } catch (Exception ex) {
            this.setErro("Houve um erro ao consultar um cliente do banco de dados\n" + ex.getMessage());
            return null;
        }

        // return, tudo ocorreu normal
        return resultado;
    }

    /**
     * obtem uma lista de reserva para um cliente apenas, dados utilizados na
     * tela de consulta da ficha do cliente
     *
     * @return
     */
    public ArrayList<VoHorarioSquash> obterListaReservaCliente() {
        // cria objeto de retorno
        ArrayList<VoHorarioSquash> lista = new ArrayList<>();
        
        try {
            // set vo no dao
            this.getDao().setVo(this.getVo());

            // obtem lista
            Consulta resultado = this.getDao().consultaObterListaReservaCliente();

            // percorre o resultado
            while (resultado.next()) {
                // cria vo auxiliar
                VoHorarioSquash voAux = new VoHorarioSquash(resultado.getInt(1),
                        resultado.getInt(3), resultado.getString(2),
                        resultado.getBoolean(4));

                // adiciona resultado
                lista.add(voAux);
            }
        } catch (Exception ex) {
            this.setErro("Houve um erro ao consultar um cliente do banco de dados\n" + ex.getMessage());
            return null;
        }

        // return, tudo ocorreu normal
        return lista;
    }

    /**
     *
     * @return
     */
    @Override
    public boolean validar() {
        // se for aula, somente um cliente pode fazer a reserva
        if (!this.getVo().isJogo()) {
            if (this.getVo().getClientes().size() > 1) {
                this.setErro("A reserva de uma quadra para aula deve ser feita"
                        + " para somente um cliente!");
                return false;
            }
        }

        // return
        return true;
    }

    /**
     *
     * @return
     */
    @Override
    public int proximoCodigoLivre() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    /**
     *
     * @return
     */
    @Override
    public String getErro() {
        return this.erro;
    }

    // getters and setters
    public VoHorarioSquash getVo() {
        return vo;
    }
    
    public BoConexao getConexao() {
        return conexao;
    }
    
    public DaoHorariosSquash getDao() {
        return dao;
    }
    
    public void setVo(VoHorarioSquash vo) {
        this.vo = vo;
    }
    
    public void setErro(String erro) {
        this.erro = erro;
    }
}
