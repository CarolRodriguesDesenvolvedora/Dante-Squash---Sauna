/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package model.entidades;

import java.io.Serializable;
import model.entidades.Consulta;

/**
 *
 * @author dlnotari
 */
public interface I_BO extends Serializable{
    public boolean salvar();
    public boolean excluir();
    public boolean consultarCodigo(int codigo);
    public Consulta obterLista();
    public boolean validar();
    public String getErro();   
    public int proximoCodigoLivre();
}
