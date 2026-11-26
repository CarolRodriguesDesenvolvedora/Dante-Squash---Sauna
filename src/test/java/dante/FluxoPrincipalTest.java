package dante;

import model.bo.cadastros.BoCliente;
import dao.cadastros.DaoCliente;
import dao.cadastros.DaoPagamento;
import model.bo.cadastros.BoPagamento;
import model.vo.cadastros.VoConsumo;
import model.vo.cadastros.VoPagamento;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import static org.mockito.Mockito.*;
import org.mockito.Mockito;
import model.bo.cadastros.RegraPagamento;
import model.bo.servicos.CalculoMensalidade;
import model.bo.bd.BoConexao;
import model.vo.cadastros.VoCliente;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** CT-01 a CT-03: regras funcionais sem dependência de banco. */
class FluxoPrincipalTest {
    @Test void ct01_nomeAcimaDe50CaracteresDeveSerRecusado() {
        VoCliente cliente = new VoCliente(10, "", new String(new char[51]).replace('\0', 'A'), "", "");
        BoCliente bo = new BoCliente(cliente, new BoConexao());
        assertFalse(bo.validar());
        assertTrue(bo.getErro().contains("50 caracteres"));
    }

    @Test void ct01_nomeNoLimiteDe50CaracteresDeveSerAceito() {
        VoCliente cliente = new VoCliente(10, "", new String(new char[50]).replace('\0', 'A'), "", "");
        assertTrue(new BoCliente(cliente, new BoConexao()).validar());
    }

    @Test void ct01_clienteComHistoricoNaoPodeSerExcluido() throws Exception {
        DaoCliente dao = Mockito.mock(DaoCliente.class);
        when(dao.existeChaveEstrangeira()).thenReturn(true);
        BoCliente bo = new BoCliente(new VoCliente(10, "", "Cliente válido", "", ""), new BoConexao(), dao);
        assertFalse(bo.excluir());
        assertTrue(bo.getErro().contains("não pode ser excluído"));
        Mockito.verify(dao, Mockito.never()).excluir();
    }

    @Test void ct02_pagamentoParcialComDescontoGeraSaldoDe40Reais() {
        double diferenca = RegraPagamento.calcularDiferenca(150.00, 100.00, 10.00);
        assertEquals(40.00, diferenca, 0.001);
        assertFalse(RegraPagamento.pagamentoTotal(diferenca));
    }

    @Test void ct02_pagamentoIntegralComDescontoNaoDeveGerarSaldo() {
        double diferenca = RegraPagamento.calcularDiferenca(150.00, 140.00, 10.00);
        assertEquals(0.00, diferenca, 0.001);
        assertTrue(RegraPagamento.pagamentoTotal(diferenca));
    }

    @Test void ct03_calculaMensalidadeDeJogoEAula() {
        assertEquals(100.00, CalculoMensalidade.calcular(true, 200.00, 60.00, 2, 4), 0.001);
        assertEquals(240.00, CalculoMensalidade.calcular(false, 200.00, 60.00, 2, 4), 0.001);
    }

    @Test void ct03_jogoSemClientesDeveSerRecusado() {
        assertThrows(IllegalArgumentException.class,
            () -> CalculoMensalidade.calcular(true, 200.00, 60.00, 0, 4));
    }
    @Test void ct02_fluxoCompletoComDaoSimulado() throws Exception {
        DaoPagamento dao = mock(DaoPagamento.class);
        when(dao.totalPagar()).thenReturn(150.0);
        when(dao.salvar(true)).thenReturn(true);
        when(dao.alterarPagoConsumosCliente(10)).thenReturn(true);
        when(dao.criarConsumoCliente(any(VoConsumo.class))).thenReturn(true);
        VoPagamento pagamento = new VoPagamento(10, 10022026, 100);
        BoPagamento bo = new BoPagamento(pagamento, new BoConexao(), dao, saldo -> 3);
        bo.setValorPago(100);
        bo.setDesconto(10);
        assertTrue(bo.salvar(), bo.getErro());
        assertFalse(pagamento.isPagarTudo());
        ArgumentCaptor<VoConsumo> saldo = ArgumentCaptor.forClass(VoConsumo.class);
        InOrder ordem = inOrder(dao);
        ordem.verify(dao).salvar(true);
        ordem.verify(dao).alterarPagoConsumosCliente(10);
        ordem.verify(dao).criarConsumoCliente(saldo.capture());
        assertEquals(10, saldo.getValue().getCodigoCliente());
        assertEquals(0, saldo.getValue().getCodigo());
        assertEquals(3, saldo.getValue().getSequencia());
        assertEquals(1, saldo.getValue().getQuantidade());
        assertEquals(40, saldo.getValue().getPreco(), 0.001);
        assertFalse(saldo.getValue().isPago());
    }

    @Test void ct02_fluxoTotalNaoSolicitaNovoConsumo() throws Exception {
        DaoPagamento dao = mock(DaoPagamento.class);
        when(dao.totalPagar()).thenReturn(150.0);
        when(dao.salvar(true)).thenReturn(true);
        when(dao.alterarPagoConsumosCliente(10)).thenReturn(true);
        VoPagamento pagamento = new VoPagamento(10, 10022026, 140);
        BoPagamento bo = new BoPagamento(pagamento, new BoConexao(), dao, saldo -> {
            throw new AssertionError("Pagamento total não pode solicitar sequência de saldo");
        });
        bo.setValorPago(140);
        bo.setDesconto(10);
        assertTrue(bo.salvar(), bo.getErro());
        assertTrue(pagamento.isPagarTudo());
        verify(dao).alterarPagoConsumosCliente(10);
        verify(dao, never()).criarConsumoCliente(any(VoConsumo.class));
    }

    @Test void ct03_calendarioDistingueQuatroECincoAulas() {
        assertEquals(4, utils.Data.numeroDiasMes("10022026", 1));
        assertEquals(5, utils.Data.numeroDiasMes("10032026", 1));
    }
}
