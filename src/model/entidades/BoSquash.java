/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package model.entidades;

import database.E_BD;
import model.dao.DaoSquash;
import model.entidades.Consulta;

import database.BoConexao;

/**
 *
 * @author Daniel
 */
public class BoSquash {
    // atributos
    private DaoSquash dao;

    // construtor
    public BoSquash(BoConexao boConexao) {
        this.dao = new DaoSquash(boConexao);
    }

    /**
     * recupera os dados de reserva de uma quadra de squash
     * @param dia
     * @param quadra
     * @return
     * @throws SQLException
     * @throws E_BD
     * @throws ClassNotFoundException 
     */
    public Consulta obterLista(int dia, String horario, int quadra) throws E_BD, ClassNotFoundException {
        return this.getDao().consultaObterLista(dia, horario, quadra);
    }    
    
    /**
     * getters and setters
     * @return 
     */
    public DaoSquash getDao() {
        return dao;
    }
}
