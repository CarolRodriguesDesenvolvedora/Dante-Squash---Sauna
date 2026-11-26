package dante;

import model.bo.cadastros.BoPagamento;
import model.bo.servicos.BoMensalidade;
import model.vo.cadastros.VoPagamento;
import model.vo.cadastros.VoValores;
import model.vo.servicos.VoHorarioSquash;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

/** CT-02/03: executa BOs de produção e verifica seus efeitos persistidos. */
@Testcontainers
class FluxoPrincipalIntegracaoTest extends PostgresFixture {
    @Container static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");
    @Override PostgreSQLContainer<?> postgres() { return POSTGRES; }
    private static final double EPS = 0.001;

    private void prepararDivida() throws Exception {
        criarBanco();
        inserirCliente(10, "Cliente teste");
        executar("insert into produtos values (2,'Produto teste',150,'un')");
        executar("insert into consumos values (10,10022026,1,2,1,150,false)");
        conexao.commit();
    }

    private void pagar(double pago) throws Exception {
        BoPagamento bo = new BoPagamento(new VoPagamento(10, 10022026, pago), boConexao);
        bo.setValorPago(pago);
        bo.setDesconto(10);
        assertEquals(150, bo.totalPagar(), EPS);
        assertTrue(bo.salvar(), bo.getErro());
    }

    @Test void ct02_pagamentoParcialPersistePagamentoQuitacaoDescontoESaldo() throws Exception {
        prepararDivida();
        pagar(100);
        assertEquals(1, consultar("select count(*) from pagamentos where codigo_cliente=10 and valor=100 and not pagto_total"));
        assertEquals(1, consultar("select count(*) from consumos where codigo_cliente=10 and codigo_produto=2 and pago"));
        // O legado representa o desconto por um lançamento negativo já pago.
        assertEquals(1, consultar("select count(*) from consumos where codigo_cliente=10 and codigo_produto=0 and valor=-10 and pago"));
        assertEquals(1, consultar("select count(*) from consumos where codigo_cliente=10 and codigo_produto=0 and valor=40 and quantidade=1 and not pago"));
        assertEquals(40, consultar("select sum(valor*quantidade) from consumos where codigo_cliente=10 and not pago"), EPS);
    }

    @Test void ct02_pagamentoTotalNaoDeixaSaldoEmAberto() throws Exception {
        prepararDivida();
        pagar(140);
        assertEquals(1, consultar("select count(*) from pagamentos where codigo_cliente=10 and valor=140 and pagto_total"));
        assertEquals(0, consultar("select count(*) from consumos where codigo_cliente=10 and not pago"));
        assertEquals(1, consultar("select count(*) from consumos where codigo_cliente=10 and codigo_produto=0 and valor=-10 and pago"));
    }

    private BoMensalidade prepararReservas() throws Exception {
        criarBanco();
        inserirCliente(10, "Ana"); inserirCliente(11, "Bruno"); inserirCliente(12, "Carla");
        executar("insert into horariossquash values (1,'18:00',1,10,true),(1,'18:00',1,11,true),(1,'19:30',1,12,false)");
        conexao.commit();
        return new BoMensalidade(new VoHorarioSquash(), boConexao);
    }

    private VoValores valores() { return new VoValores(1, 25, 60, 200, 220, 260, 5, 15, 25); }

    @Test void ct03_geraCobrancasDeJogoEAulaSemDuplicar() throws Exception {
        BoMensalidade bo = prepararReservas();
        // Fevereiro/2026 tem exatamente quatro segundas-feiras; mês Calendar = 1.
        assertTrue(bo.gerarMensalidades(1, 2026, "10022026", valores()), bo.getErro());
        assertEquals(2, consultar("select count(*) from consumos where codigo_cliente in (10,11) and codigo_produto=-1 and valor=100 and not pago"));
        assertEquals(1, consultar("select count(*) from consumos where codigo_cliente=12 and codigo_produto=-1 and valor=240 and not pago"));
        assertEquals(3, consultar("select count(*) from mensalidades"));
        assertTrue(bo.gerarMensalidades(1, 2026, "10022026", valores()), bo.getErro());
        assertEquals(3, consultar("select count(*) from consumos where codigo_produto=-1"));
        assertEquals(3, consultar("select count(*) from mensalidades"));
    }

    @Test void ct03_aulaComCincoOcorrenciasGera300Reais() throws Exception {
        BoMensalidade bo = prepararReservas();
        assertTrue(bo.gerarMensalidades(2, 2026, "10032026", valores()), bo.getErro());
        assertEquals(1, consultar("select count(*) from consumos where codigo_cliente=12 and codigo_produto=-1 and valor=300"));
    }

    @Test void ct03_multasSomenteParaJogoInadimplenteUmaVezPorFaixa() throws Exception {
        BoMensalidade bo = prepararReservas();
        assertTrue(bo.gerarMensalidades(1, 2026, "05022026", valores()), bo.getErro());
        // Data de um dígito (SQL inteiro perde o zero inicial): cliente 10 quitado.
        executar("update consumos set pago=true where codigo_cliente=10 and codigo_produto=-1");
        conexao.commit();
        assertFalse(bo.gerarMultas(10, 1, 2026, "10022026", valores()));
        assertEquals(0, consultar("select count(*) from consumos where codigo_produto in (-2,-3)"));
        assertTrue(bo.gerarMultas(15, 1, 2026, "15022026", valores()), bo.getErro());
        assertEquals(1, consultar("select count(*) from consumos where codigo_cliente=11 and codigo_produto=-2 and valor=10 and not pago"));
        assertFalse(bo.gerarMultas(15, 1, 2026, "15022026", valores()));
        assertTrue(bo.gerarMultas(25, 1, 2026, "25022026", valores()), bo.getErro());
        assertEquals(1, consultar("select count(*) from consumos where codigo_cliente=11 and codigo_produto=-3 and valor=20 and not pago"));
        assertFalse(bo.gerarMultas(25, 1, 2026, "25022026", valores()));
        assertEquals(2, consultar("select count(*) from consumos where codigo_produto in (-2,-3)"));
    }
}
