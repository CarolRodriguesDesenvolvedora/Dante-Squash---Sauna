package database;

import database.E_BD;
import database.I_Transacao;


/**
 * Unit of Work + Execute Around (P-01).
 * Abre a transação, executa a operação e faz commit se ela retornar true
 * ou rollback se retornar false ou lançar exceção. Se já houver uma transação
 * aberta, a operação participa dela e quem abriu decide o commit/rollback.
 */
public class UnidadeDeTrabalho {

    public interface Operacao {
        boolean executar() throws Exception;
    }

    private final I_Transacao transacao;
    private String erro;

    public UnidadeDeTrabalho(I_Transacao transacao) {
        this.transacao = transacao;
        this.erro = "";
    }

    public boolean executar(Operacao operacao) {
        this.erro = "";

        // participa da transação já aberta
        if (this.transacao.isTransacaoAberta()) {
            try {
                return operacao.executar();
            } catch (RuntimeException ex) {
                this.erro = ex.toString();
                throw ex;
            } catch (Exception ex) {
                this.erro = ex.toString();
                return false;
            }
        }

        this.transacao.iniciarTransacao();
        boolean sucesso = false;
        try {
            sucesso = operacao.executar();
        } catch (RuntimeException ex) {
            this.erro = ex.toString();
            throw ex;
        } catch (Exception ex) {
            this.erro = ex.toString();
        } finally {
            // RuntimeException também desfaz a transação e segue propagando
            sucesso = this.encerrar(sucesso);
        }
        return sucesso;
    }

    private boolean encerrar(boolean sucesso) {
        try {
            if (sucesso) {
                this.transacao.commit();
            } else {
                this.transacao.rollback();
            }
            return sucesso;
        } catch (Exception ex) {
            this.erro = this.erro + " " + ex.toString();
            return false;
        }
    }

    public String getErro() {
        return erro;
    }
}
