package bdd.fakes;

import dao.bd.E_BD;
import dao.cadastros.I_DaoProduto;
import model.vo.cadastros.VoProduto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class DaoProdutoEmMemoria implements I_DaoProduto {

    private final Map<Integer, VoProduto> banco = new LinkedHashMap<>();
    private VoProduto vo = new VoProduto();

    @Override
    public VoProduto getVo() {
        return this.vo;
    }

    @Override
    public void setVo(VoProduto vo) {
        this.vo = vo;
    }

    @Override
    public boolean salvar(boolean gerarCodigo) throws SQLException, E_BD, ClassNotFoundException {
        if (this.vo == null) {
            return false;
        }
        if (gerarCodigo && this.vo.getCodigo() <= 0) {
            this.vo.setCodigo(proximoCodigoLivre());
        }
        banco.put(this.vo.getCodigo(), new VoProduto(
                this.vo.getCodigo(),
                this.vo.getDescricao(),
                this.vo.getPreco(),
                this.vo.getUnidade()
        ));
        return true;
    }

    @Override
    public boolean excluir() throws SQLException, E_BD, ClassNotFoundException {
        if (this.vo == null) {
            return false;
        }
        return banco.remove(this.vo.getCodigo()) != null;
    }

    @Override
    public ResultSet obterLista() throws SQLException, E_BD, ClassNotFoundException {
        return null;
    }

    @Override
    public ResultSet obterLista(boolean tudo) throws SQLException, E_BD, ClassNotFoundException {
        return null;
    }

    @Override
    public boolean existeCodigo() throws SQLException, E_BD, ClassNotFoundException {
        return this.vo != null && banco.containsKey(this.vo.getCodigo());
    }

    @Override
    public boolean consultarCodigo() throws SQLException, E_BD, ClassNotFoundException {
        if (this.vo == null || !banco.containsKey(this.vo.getCodigo())) {
            return false;
        }
        VoProduto encontrado = banco.get(this.vo.getCodigo());
        this.vo.setDescricao(encontrado.getDescricao());
        this.vo.setPreco(encontrado.getPreco());
        this.vo.setUnidade(encontrado.getUnidade());
        return true;
    }

    @Override
    public int proximoCodigoLivre() throws SQLException, E_BD, ClassNotFoundException {
        int max = 1;
        for (Integer codigo : banco.keySet()) {
            if (codigo > max) {
                max = codigo;
            }
        }
        return max + 1;
    }

    @Override
    public boolean existeChaveEstrangeira() throws SQLException, E_BD, ClassNotFoundException {
        return false;
    }
}
