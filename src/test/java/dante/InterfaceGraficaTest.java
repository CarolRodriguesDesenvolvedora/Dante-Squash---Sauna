package dante;

import gui.view.servicos.GuiHorariosSquash;
import gui.view.servicos.GuiSauna;
import model.vo.cadastros.VoValores;
import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.DialogFixture;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.core.matcher.DialogMatcher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import javax.swing.JFrame;
import java.awt.GraphicsEnvironment;
import static org.junit.jupiter.api.Assertions.*;

/** CT-07/08: telas reais, interação por AssertJ Swing, diálogos e persistência em PostgreSQL. */
@Testcontainers
class InterfaceGraficaTest extends PostgresFixture {
    @Container static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");
    @Override PostgreSQLContainer<?> postgres() { return POSTGRES; }
    private Robot robot;
    private final VoValores valores = new VoValores(1, 25, 60, 200, 220, 260, 5, 15, 25);

    @BeforeEach void prepararInterface() throws Exception {
        assertFalse(GraphicsEnvironment.isHeadless(), "CT-07/08 requerem ambiente gráfico. Use sessão desktop ou xvfb-run.");
        criarBanco();
        robot = BasicRobot.robotWithNewAwtHierarchy();
    }

    @AfterEach void liberarInterface() {
        if (robot != null) robot.cleanUp();
    }

    private DialogFixture dialogo(String titulo) {
        return WindowFinder.findDialog(DialogMatcher.withTitle(titulo)).withTimeout(10000).using(robot);
    }

    @Test void ct07_saunaBloqueiaDataRetroativaEIncluiClienteHoje() throws Exception {
        GuiSauna sauna = GuiActionRunner.execute(() -> new GuiSauna(null, boConexao, () -> valores));
        JFrame janela = GuiActionRunner.execute(() -> {
            JFrame f = new JFrame("Sauna - teste");
            f.setContentPane(sauna);
            f.pack();
            return f;
        });
        FrameFixture tela = new FrameFixture(robot, janela);
        tela.show();
        // O JCalendar seleciona hoje no construtor. A posição anterior corresponde a ontem.
        int hoje = GuiActionRunner.execute(() -> sauna.getjComboBoxData().getSelectedIndex());
        assertTrue(hoje > 0);
        tela.comboBox("dataSauna").selectItem(hoje - 1);
        tela.button("adicionarClienteSauna").click();
        DialogFixture erro = dialogo("Cadastrar Cliente Sauna");
        erro.optionPane().requireErrorMessage().requireMessage("Não é possível cadastrar "
                + "um cliente para a data selecionada!\nSomente é possível "
                + "cadastrar clientes para o dia de hoje!\nSelecione a data corrente!");
        erro.optionPane().okButton().click();
        assertEquals(0, consultar("select count(*) from consumos"));
        assertEquals(0, consultar("select count(*) from consumossauna"));

        tela.comboBox("dataSauna").selectItem(hoje);
        tela.button("adicionarClienteSauna").click();
        DialogFixture entrada = dialogo("Cadastrar Cliente Sauna");
        entrada.textBox().enterText("Cliente de teste");
        entrada.optionPane().okButton().click();
        robot.waitForIdle();
        tela.list("clientesSauna").requireItemCount(1);
        assertEquals("Cliente de teste", tela.list("clientesSauna").contents()[0]);
        int data = Integer.parseInt(utils.ValidarStrings.getDataHoje());
        assertEquals(1, consultar("select count(*) from consumos c join consumossauna s using(codigo_cliente,data,sequencia) "
                + "where c.codigo_cliente=0 and c.codigo_produto=1 and c.quantidade=1 and c.valor=25 and not c.pago "
                + "and c.data=" + data + " and s.nome='Cliente de teste'"));
    }

    @Test void ct08_reservaDeAulaRecusaSegundoAluno() throws Exception {
        inserirCliente(10, "Ana"); inserirCliente(11, "Bruno"); conexao.commit();
        GuiHorariosSquash squash = GuiActionRunner.execute(() -> new GuiHorariosSquash(null, false, boConexao, () -> valores));
        DialogFixture tela = new DialogFixture(robot, squash);
        tela.show();
        // Carrega clientes também se o gerenciador de janelas não emitir windowActivated.
        GuiActionRunner.execute(() -> squash.getCo().carregarListaClientes());
        tela.radioButton("aulaSquash").check();
        tela.comboBox("clienteSquash").selectItem("Ana");
        tela.button("inserirClienteSquash").click();
        tela.comboBox("clienteSquash").selectItem("Bruno");
        tela.button("inserirClienteSquash").click();
        tela.textBox("clientesReservaSquash").requireText("Ana\nBruno\n");
        tela.button("salvarReservaSquash").click();
        DialogFixture erro = dialogo("Cadastrar Horarios Quadra de Squash");
        erro.optionPane().requireErrorMessage().requireMessage("A reserva de uma quadra para aula deve ser feita para somente um cliente!");
        erro.optionPane().okButton().click();
        assertEquals(0, consultar("select count(*) from horariossquash"));
    }
}
