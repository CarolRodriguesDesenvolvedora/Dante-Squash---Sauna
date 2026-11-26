package dante;

import dao.bd.I_Transacao;
import model.bo.bd.UnidadeDeTrabalho;
import org.junit.jupiter.api.Test;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** CT-05: rollback e recuperação da sessão após erro SQL. */
class TransacaoTest {
    @Test void ct05_falhaSqlExecutaRollback() throws Exception {
        I_Transacao transacao = mock(I_Transacao.class);
        when(transacao.isTransacaoAberta()).thenReturn(false);
        UnidadeDeTrabalho unidade = new UnidadeDeTrabalho(transacao);
        boolean resultado = unidade.executar(() -> { throw new SQLException("fk_consumos"); });
        assertFalse(resultado);
        verify(transacao).iniciarTransacao();
        verify(transacao).rollback();
        verify(transacao, never()).commit();
    }

    @Test void ct05_operacaoPosteriorPodeSerConfirmada() throws Exception {
        I_Transacao transacao = mock(I_Transacao.class);
        when(transacao.isTransacaoAberta()).thenReturn(false);
        UnidadeDeTrabalho unidade = new UnidadeDeTrabalho(transacao);
        assertTrue(unidade.executar(() -> true));
        verify(transacao).commit();
        verify(transacao, never()).rollback();
    }
}
