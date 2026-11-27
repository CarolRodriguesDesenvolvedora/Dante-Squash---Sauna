/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package database;

import database.DaoBackupTabelas;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import model.entidades.Consulta;

import model.entidades.BoCliente;
import model.entidades.BoConsumo;
import model.entidades.BoPagamento;
import model.entidades.BoProduto;
import model.entidades.BoValores;
import model.entidades.BoHorarioSquash;
import model.entidades.BoMensalidade;
import model.entidades.BoSauna;
import model.entidades.VoCliente;
import model.entidades.VoConsumo;
import model.entidades.VoPagamento;
import model.entidades.VoProduto;
import model.entidades.VoValores;
import model.entidades.VoHorarioSquash;
import model.entidades.VoMensalidade;

/**
 *
 * @author dlnotari
 */
public class BoBackupTabelas {
    // atributos
    private DaoBackupTabelas dao;
    private BoConexao conexao;
    private String    erro;
    
    // construtor
    public BoBackupTabelas(BoConexao conexao) {
        this.dao = new DaoBackupTabelas();
        this.conexao = conexao;
    }

    /***
     * salvar dados da tabela produtos
     * @return 
     */
    public boolean salvarTabelaProdutos() throws FileNotFoundException, IOException{
        // gera timezone
        long timeZone = java.util.Calendar.getInstance().getTimeInMillis();
        
        // cria objeto 
        BoProduto bo = new BoProduto(new VoProduto(), this.getConexao());
        
        // obtem a lista de produtos
        Consulta rs = bo.obterLista(true);
        
        // testar resultado 
        if (rs == null){
            // não há dados a serem salvos
            this.setErro("tabela de produtos está vazia!");
            return false;
        }
        
        // testa se houve erro
        if (!bo.getErro().isEmpty()) {
            this.setErro(bo.getErro());
            return false;
        }
        
        // criar arquivo
        File file = new File(timeZone+"_produtos.txt");        
        
        // salva as informações
        this.getDao().salvarTabelaProdutos(rs, file);
        
        // retorna
        return true;        
    }
    
    /***
     * salvar dados da tabela clientes
     * @return 
     */
    public boolean salvarTabelaClientes() throws FileNotFoundException, IOException{
        // gera timezone
        long timeZone = java.util.Calendar.getInstance().getTimeInMillis();
        
        // cria objeto 
        BoCliente bo = new BoCliente(new VoCliente(), this.getConexao());
        
        // obtem a lista de produtos
        Consulta rs = bo.obterLista(true);
        
        // testar resultado 
        if (rs == null){
            // não há dados a serem salvos
            this.setErro("tabela de clientes está vazia!");
            return false;
        }        
        
        // testa se houve erro
        if (!bo.getErro().isEmpty()) {
            this.setErro(bo.getErro());
            return false;
        }
        
        // criar arquivo
        File file = new File(timeZone+"_clientes.txt");        
        
        // salva as informações
        this.getDao().salvarTabelaClientes(rs, file);
        
        // retorna
        return true;        
    }    
    
    /***
     * salvar dados da tabela valores
     * @return 
     */
    public boolean salvarTabelaValores() throws FileNotFoundException, IOException{
        // gera timezone
        long timeZone = java.util.Calendar.getInstance().getTimeInMillis();
        
        // cria objeto 
        BoValores bo = new BoValores(new VoValores(), this.getConexao());
        
        // obtem a lista de produtos
        Consulta rs = bo.obterLista();
        
        // testar resultado 
        if (rs == null){
            // não há dados a serem salvos
            this.setErro("tabela de valores está vazia!");
            return false;
        }        
        
        // testa se houve erro
        if (!bo.getErro().isEmpty()) {
            this.setErro(bo.getErro());
            return false;
        }
        
        // criar arquivo
        File file = new File(timeZone+"_valores.txt");        
        
        // salva as informações
        this.getDao().salvarTabelaValores(rs, file);
        
        // retorna
        return true;        
    }     
    
    /***
     * salvar dados da tabela consumos
     * @return 
     */
    public boolean salvarTabelaConsumos() throws FileNotFoundException, IOException{
        // gera timezone
        long timeZone = java.util.Calendar.getInstance().getTimeInMillis();
        
        // cria objeto 
        BoConsumo bo = new BoConsumo(new VoConsumo(), this.getConexao());
        
        // obtem a lista de produtos
        Consulta rs = bo.obterLista(true);
        
        // testar resultado 
        if (rs == null){
            // não há dados a serem salvos
            this.setErro("tabela de consumos está vazia!");
            return false;
        }        
        
        // testa se houve erro
        if (!bo.getErro().isEmpty()) {
            this.setErro(bo.getErro());
            return false;
        }
        
        // criar arquivo
        File file = new File(timeZone+"_consumos.txt");        
        
        // salva as informações
        this.getDao().salvarTabelaConsumos(rs, file);
        
        // retorna
        return true;        
    }     
    
    /***
     * salvar dados da tabela consumosSauna
     * @return 
     */
    public boolean salvarTabelaConsumosSauna() throws FileNotFoundException, IOException{
        // gera timezone
        long timeZone = java.util.Calendar.getInstance().getTimeInMillis();
        
        // cria objeto 
        BoSauna bo = new BoSauna(this.getConexao());
        
        // obtem a lista de produtos
        Consulta rs = bo.obterLista(1);
        
        // testar resultado 
        if (rs == null){
            // não há dados a serem salvos
            this.setErro("tabela de consumosSauna está vazia!");
            return false;
        }        
        
        // testa se houve erro
        if (!bo.getErro().isEmpty()) {
            this.setErro(bo.getErro());
            return false;
        }
        
        // criar arquivo
        File file = new File(timeZone+"_consumossauna.txt");        
        
        // salva as informações
        this.getDao().salvarTabelaConsumosSauna(rs, file);
        
        // retorna
        return true;        
    }     

    /***
     * salvar dados da tabela pagamentos
     * @return 
     */
    public boolean salvarTabelaPagamentos() throws FileNotFoundException, IOException{
        // gera timezone
        long timeZone = java.util.Calendar.getInstance().getTimeInMillis();
        
        // cria objeto 
        BoPagamento bo = new BoPagamento(new VoPagamento(), this.getConexao());
        
        // obtem a lista de produtos
        Consulta rs = bo.obterLista(true);
        
        // testar resultado 
        if (rs == null){
            // não há dados a serem salvos
            this.setErro("tabela de pagamentos está vazia!");
            return false;
        }        
        
        // testa se houve erro
        if (!bo.getErro().isEmpty()) {
            this.setErro(bo.getErro());
            return false;
        }
        
        // criar arquivo
        File file = new File(timeZone+"_pagamentos.txt");        
        
        // salva as informações
        this.getDao().salvarTabelaPagamentos(rs, file);
        
        // retorna
        return true;        
    }     

    
    /***
     * salvar dados da tabela horariosSquash
     * @return 
     */
    public boolean salvarTabelaHorariosSquash() throws FileNotFoundException, IOException{
        // gera timezone
        long timeZone = java.util.Calendar.getInstance().getTimeInMillis();
        
        // cria objeto 
        BoHorarioSquash bo = new BoHorarioSquash(new VoHorarioSquash(), this.getConexao());
        
        // obtem a lista de produtos
        Consulta rs = bo.obterLista(true);
        
        // testar resultado 
        if (rs == null){
            // não há dados a serem salvos
            this.setErro("tabela de horariosSquash está vazia!");
            return false;
        }        
        
        // testa se houve erro
        if (!bo.getErro().isEmpty()) {
            this.setErro(bo.getErro());
            return false;
        }
        
        // criar arquivo
        File file = new File(timeZone+"_horariossquash.txt");        
        
        // salva as informações
        this.getDao().salvarTabelaHorariosSquash(rs, file);
        
        // retorna
        return true;        
    }     
    
    /***
     * salvar dados da tabela horariosSquash
     * @return 
     */
    public boolean salvarTabelaMensalidade() throws FileNotFoundException, IOException{
        // gera timezone
        long timeZone = java.util.Calendar.getInstance().getTimeInMillis();
        
        // cria objeto 
        BoMensalidade bo = new BoMensalidade(new VoMensalidade(), this.getConexao());
        
        // obtem a lista de produtos
        Consulta rs = bo.obterLista();
        
        // testar resultado 
        if (rs == null){
            // não há dados a serem salvos
            this.setErro("tabela de mensalidade está vazia!");
            return false;
        }        
        
        // testa se houve erro
        if (!bo.getErro().isEmpty()) {
            this.setErro(bo.getErro());
            return false;
        }
        
        // criar arquivo
        File file = new File(timeZone+"_mensalidade.txt");        
        
        // salva as informações
        this.getDao().salvarTabelaMensalidade(rs, file);
        
        // retorna
        return true;        
    }      
    
    // getters and setters
    private DaoBackupTabelas getDao() {
        return dao;
    }

    public BoConexao getConexao() {
        return conexao;
    }

    public String getErro() {
        return erro;
    }

    public void setErro(String erro) {
        this.erro = erro;
    }
}
