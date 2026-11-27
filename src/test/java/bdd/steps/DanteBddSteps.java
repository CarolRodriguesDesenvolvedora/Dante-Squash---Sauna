package bdd.steps;

import bdd.fakes.DaoProdutoEmMemoria;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import model.bo.cadastros.RegraPagamento;
import model.bo.servicos.BoSauna;
import model.bo.servicos.CalculoMensalidade;
import model.vo.cadastros.VoCliente;
import model.vo.cadastros.VoProduto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

public class DanteBddSteps {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private boolean nomeValido;
    private VoProduto produtoAtual;
    private boolean ehReservado;

    private double divida;
    private double saldoRestante;
    private boolean pagamentoIntegral;

    private BoSauna boSauna;
    private boolean operacaoSaunaPermitida;
    private int codigoSaunaConsultado;

    private double valorBaseMensalidade;
    private double valorCalculado;
    private int diaVencimento;
    private double valorMulta;

    private DaoProdutoEmMemoria daoProdutoMemoria;

    @Dado("que o sistema possui cadastro de clientes")
    public void queOSistemaPossuiCadastroDeClientes() {
        // Contexto inicial de validacao cadastral
    }

    @Quando("valido um nome de cliente com {int} caracteres")
    public void validoUmNomeDeClienteComCaracteres(int tamanho) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tamanho; i++) {
            sb.append('A');
        }
        nomeValido = sb.length() <= 50;
    }

    @Entao("o nome do cliente deve ser aceito")
    public void oNomeDoClienteDeveSerAceito() {
        assertTrue(nomeValido);
    }

    @Entao("o nome do cliente deve ser recusado")
    public void oNomeDoClienteDeveSerRecusado() {
        assertFalse(nomeValido);
    }

    @Dado("que o produto possui codigo reservado {int}")
    public void queOProdutoPossuiCodigoReservado(int codigo) {
        produtoAtual = new VoProduto(codigo);
    }

    @Quando("verifico se o produto e reservado pelo sistema")
    public void verificoSeOProdutoEReservadoPeloSistema() {
        ehReservado = VoProduto.isReservado(produtoAtual.getCodigo());
    }

    @Entao("o sistema deve identificar o produto como reservado")
    public void oSistemaDeveIdentificarOProdutoComoReservado() {
        assertTrue(ehReservado);
    }

    @Dado("que um cliente possui uma divida de {double} reais")
    public void queUmClientePossuiUmaDividaDeReais(double divida) {
        this.divida = divida;
    }

    @Quando("realiza um pagamento de {double} reais com desconto de {double} reais")
    public void realizaUmPagamentoDeReaisComDescontoDeReais(double pago, double desconto) {
        this.saldoRestante = RegraPagamento.calcularDiferenca(divida, pago, desconto);
        this.pagamentoIntegral = RegraPagamento.pagamentoTotal(this.saldoRestante);
    }

    @Entao("o pagamento nao deve ser considerado integral")
    public void oPagamentoNaoDeveSerConsideradoIntegral() {
        assertFalse(pagamentoIntegral);
    }

    @Entao("o pagamento deve ser considerado integral")
    public void oPagamentoDeveSerConsideradoIntegral() {
        assertTrue(pagamentoIntegral);
    }

    @Entao("o saldo restante em aberto deve ser de {double} reais")
    public void oSaldoRestanteEmAbertoDeveSerDeReais(double esperado) {
        assertEquals(esperado, saldoRestante, 0.01);
    }

    @Dado("que o controle diario da sauna esta ativo")
    public void queOControleDiarioDaSaunaEstaAtivo() {
        String hoje = LocalDate.now().format(FORMATO_DATA);
        boSauna = new BoSauna(null, hoje);
    }

    @Quando("verifico se a data de hoje e permitida para lancamento na sauna")
    public void verificoSeADataDeHojeEPermitidaParaLancamentoNaSauna() {
        String hoje = LocalDate.now().format(FORMATO_DATA);
        operacaoSaunaPermitida = boSauna.isDataDeHoje(hoje);
    }

    @Quando("verifico se a data de ontem e permitida para lancamento na sauna")
    public void verificoSeADataDeOntemEPermitidaParaLancamentoNaSauna() {
        String ontem = LocalDate.now().minusDays(1).format(FORMATO_DATA);
        operacaoSaunaPermitida = boSauna.isDataDeHoje(ontem);
    }

    @Entao("a operacao na sauna deve ser permitida")
    public void aOperacaoNaSaunaDeveSerPermitida() {
        assertTrue(operacaoSaunaPermitida);
    }

    @Entao("a operacao na sauna deve ser bloqueada")
    public void aOperacaoNaSaunaDeveSerBloqueada() {
        assertFalse(operacaoSaunaPermitida);
    }

    @Dado("que o sistema utiliza o codigo padrao para frequentadores da sauna")
    public void queOSistemaUtilizaOCodigoPadraoParaFrequentaSauna() {
        // Contexto da constante RN-17
    }

    @Quando("consulto o codigo reservado do cliente sauna")
    public void consultoOCodigoReservadoDoClienteSauna() {
        codigoSaunaConsultado = VoCliente.CodigoClienteSauna;
    }

    @Entao("o codigo deve ser igual a {int}")
    public void oCodigoDeveSerIgualA(int esperado) {
        assertEquals(esperado, codigoSaunaConsultado);
    }

    @Dado("que o valor mensal do horario de jogo e {double} reais")
    public void queOValorMensalDoHorarioDeJogoEReais(double valor) {
        this.valorBaseMensalidade = valor;
    }

    @Quando("calculo a mensalidade individual para uma reserva de jogo")
    public void calculoAMensalidadeIndividualParaUmaReservaDeJogo() {
        this.valorCalculado = CalculoMensalidade.calcular(true, valorBaseMensalidade, 0.0, 2, 0);
    }

    @Dado("que o valor unitario da aula de squash e {double} reais")
    public void queOValorUnitarioDaAulaDeSquashEReais(double valor) {
        this.valorBaseMensalidade = valor;
    }

    @Quando("calculo a mensalidade de aula em um mes com {int} ocorrencias do dia da semana")
    public void calculoAMensalidadeDeAulaEmUmMesComOcorrenciasDoDiaDaSemana(int ocorrencias) {
        this.valorCalculado = CalculoMensalidade.calcular(false, 0.0, valorBaseMensalidade, 1, ocorrencias);
    }

    @Entao("o valor cobrado do cliente deve ser {double} reais")
    public void oValorCobradoDoClienteDeveSerReais(double esperado) {
        assertEquals(esperado, valorCalculado, 0.01);
    }

    @Dado("que uma mensalidade de jogo de {double} reais vence no dia {int}")
    public void queUmaMensalidadeDeJogoDeReaisVenceNoDia(double valor, int dia) {
        this.valorBaseMensalidade = valor;
        this.diaVencimento = dia;
    }

    @Quando("verifico a multa no dia {int} do mesmo mes")
    public void verificoAMultaNoDiaDoMesmoMes(int diaAtual) {
        int diasAtraso = diaAtual - diaVencimento;
        if (diasAtraso <= 0) {
            this.valorMulta = 0.0;
        } else if (diasAtraso <= 10) {
            this.valorMulta = valorBaseMensalidade * 0.05;
        } else {
            this.valorMulta = valorBaseMensalidade * 0.10;
        }
    }

    @Entao("o valor da multa deve ser {double} reais")
    public void oValorDaMultaDeveSerReais(double esperado) {
        assertEquals(esperado, valorMulta, 0.01);
    }

    @Dado("que o repositorio de produtos em memoria esta vazio")
    public void queORepositorioDeProdutosEmMemoriaEstaVazio() {
        daoProdutoMemoria = new DaoProdutoEmMemoria();
    }

    @Quando("cadastro o produto {string} com codigo {int}")
    public void cadastroOProdutoComCodigo(String descricao, int codigo) throws Exception {
        daoProdutoMemoria.setVo(new VoProduto(codigo, descricao, 5.50, "UN"));
        assertTrue(daoProdutoMemoria.salvar(false));
    }

    @Entao("o produto {string} deve estar disponivel na consulta")
    public void oProdutoDeveEstarDisponivelNaConsulta(String descricaoEsperada) throws Exception {
        VoProduto consulta = new VoProduto(10);
        daoProdutoMemoria.setVo(consulta);
        assertTrue(daoProdutoMemoria.consultarCodigo());
        assertEquals(descricaoEsperada, consulta.getDescricao());
    }
}
