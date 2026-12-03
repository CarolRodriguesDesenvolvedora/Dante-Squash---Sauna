/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import database.BoConexao;
import database.BoEsquemaBD;
import database.E_BD;
import java.awt.event.KeyEvent;
import java.net.URL;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import view.telas.GuiAbertura;
import view.telas.GuiCliente;
import view.telas.GuiConsumo;
import view.telas.GuiFichaCliente;
import view.telas.GuiFluxoCaixa;
import view.telas.GuiGerarMensalidades;
import view.telas.GuiHorariosSquash;
import view.telas.GuiPagamento;
import view.telas.GuiPrincipal;
import view.telas.GuiProduto;
import view.telas.GuiResumoMensal;
import view.telas.GuiSauna;
import view.telas.GuiSquash;
import view.telas.GuiValores;

/**
 * Controlador principal da aplicação Dante Squash & Sauna.
 *
 * @author dlnotari
 */
public class CoPrincipal {

    // Interfaces
    private GuiResumoMensal guiResumoMensal;
    private GuiProduto guiProduto;
    private GuiCliente guiCliente;
    private GuiPrincipal guiPrincipal;
    private GuiValores guiValores;
    private GuiConsumo guiConsumo;
    private GuiPagamento guiPagamento;
    private GuiSauna guiSauna;
    private GuiAbertura guiAbertura;
    private GuiHorariosSquash guiHorariosSquash;
    private GuiSquash guiSquash;
    private GuiFichaCliente guiFichaCliente;
    private GuiFluxoCaixa guiFluxoCaixa;
    private GuiGerarMensalidades guiGerarMensalidades;

    // Conexão com o banco de dados
    private BoConexao conexao;

    public CoPrincipal(GuiPrincipal guiPrincipal)
            throws E_BD, ClassNotFoundException, SQLException {
        this.guiPrincipal = guiPrincipal;
        this.conexao = new BoConexao();
    }

    /**
     * Configura os componentes iniciais da aplicação.
     */
    public void configuracaoInicial() {
        this.conectar();

        this.guiProduto = new GuiProduto(guiPrincipal, true, conexao);
        this.guiCliente = new GuiCliente(guiPrincipal, true, conexao);
        this.guiValores = new GuiValores(guiPrincipal, true, conexao);
        this.guiConsumo = new GuiConsumo(guiPrincipal, true, conexao);
        this.guiPagamento = new GuiPagamento(guiPrincipal, true, conexao);
        this.guiSauna = new GuiSauna(guiPrincipal, conexao);
        this.guiHorariosSquash = new GuiHorariosSquash(guiPrincipal, true, conexao);
        this.guiAbertura = new GuiAbertura();
        this.guiSquash = new GuiSquash(guiPrincipal, conexao);
        this.guiFichaCliente = new GuiFichaCliente(guiPrincipal, true, conexao);
        this.guiFluxoCaixa = new GuiFluxoCaixa(guiPrincipal, true, conexao);
        this.guiGerarMensalidades = new GuiGerarMensalidades(guiPrincipal, true, conexao);
        this.guiResumoMensal = new GuiResumoMensal(guiPrincipal, true, conexao);

        this.montarTabs();
    }

    /**
     * Monta as abas da tela principal.
     */
    private void montarTabs() {
        this.showImage();

        this.getGuiPrincipal().getjTabbedPane1().addTab(
                "Dante Squash & Sauna", null, this.getGuiAbertura(),
                "Tela de Abertura!");
        this.getGuiPrincipal().getjTabbedPane1().setMnemonicAt(0, KeyEvent.VK_0);
        this.getGuiPrincipal().getjTabbedPane1()
                .setFont(new java.awt.Font("Arial", 1, 18));

        this.getGuiPrincipal().getjTabbedPane1().addTab(
                "1. Sauna", null, this.getGuiSauna(),
                "Controle de uso e consumo da Sauna!");
        this.getGuiPrincipal().getjTabbedPane1().setMnemonicAt(1, KeyEvent.VK_1);

        this.getGuiPrincipal().getjTabbedPane1().addTab(
                "2. Squash", null, this.getGuiSquash(),
                "Controle de uso e consumo do Squash!");
        this.getGuiPrincipal().getjTabbedPane1().setMnemonicAt(2, KeyEvent.VK_2);

        this.getGuiPrincipal().getjTabbedPane1()
                .setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

        // Carrega os clientes de hoje da sauna
        this.getGuiSauna().getCo().carregarClientesSauna();

        // Esconde o menu de banco de dados
        this.getGuiPrincipal().getjMenu5().setVisible(false);

        // Carrega a grade do squash
        this.getGuiSquash().getCo().configuracaoInicial();
    }

    public void mostrarTelaProduto() {
        this.getGuiProduto().getCo().limpar();
        this.getGuiProduto().setVisible(true);
    }

    public void mostrarTelaCliente() {
        this.getGuiCliente().getCo().limpar();
        this.getGuiCliente().setVisible(true);
    }

    public void mostrarTelaValores() {
        this.getGuiValores().getCo().limpar();
        this.getGuiValores().setVisible(true);
    }

    public void mostrarTelaConsumo() {
        this.getGuiConsumo().getCo().limpar();
        this.getGuiConsumo().setVisible(true);
    }

    public void mostrarTelaPagamento() {
        this.getGuiPagamento().getCo().limpar();
        this.getGuiPagamento().setVisible(true);
    }

    public void mostrarTelaHorariosSquash() {
        this.getGuiHorariosSquash().getCo().limpar();
        this.getGuiHorariosSquash().setVisible(true);
    }

    public void mostrarTelaFichaCliente() {
        this.getGuiFichaCliente().getCo().limpar();
        this.getGuiFichaCliente().setVisible(true);
    }

    public void mostrarTelaFluxoCaixa() {
        this.getGuiFluxoCaixa().getCo().limpar();
        this.getGuiFluxoCaixa().setVisible(true);
    }

    public void mostrarTelaGerarMensalidades() {
        this.getGuiGerarMensalidades().getCo().limpar();
        this.getGuiGerarMensalidades().setVisible(true);
    }

    /**
     * Faz backup das tabelas.
     */
    public void backupTabelas() {
        CoBackupTabelas backup =
                new CoBackupTabelas(this.getGuiPrincipal(), this.getConexao());
        backup.salvarTabelas();
    }

    /**
     * Mostra o resumo mensal.
     */
    public void mostrarResumoMensal() {
        this.getGuiResumoMensal().getCo().limpar();
        this.getGuiResumoMensal().setVisible(true);
    }

    /**
     * Carrega a imagem da tela de abertura.
     *
     * O arquivo logo.JPG deve estar na raiz dos recursos do projeto,
     * de acordo com a configuração de resources do pom.xml.
     */
    private void showImage() {
        String path = "/logo.JPG";
        URL imagem = getClass().getResource(path);

        if (imagem != null) {
            ImageIcon icon = new ImageIcon(imagem);
            this.getGuiAbertura().getjButton1().setIcon(icon);
            this.getGuiAbertura().getjButton1().setText("");
            this.getGuiAbertura().getjButton1().setHorizontalAlignment(
                    javax.swing.SwingConstants.CENTER);
        } else {
            System.err.println("ERRO: Imagem não encontrada no classpath: " + path);
        }
    }

    /**
     * Estabelece a conexão com o banco de dados.
     */
    private void conectar() {
        this.conexao = new BoConexao();

        try {
            this.conexao.conectar();
        } catch (Exception ex) {
            Logger.getLogger(CoPrincipal.class.getName())
                    .log(Level.SEVERE, "Erro ao conectar ao banco de dados.", ex);

            JOptionPane.showMessageDialog(
                    this.getGuiPrincipal(),
                    "Não foi possível estabelecer uma conexão com o banco de dados!"
                    + "\nO sistema será encerrado.",
                    "Conexão com o Banco de Dados",
                    JOptionPane.ERROR_MESSAGE);

            System.exit(-1);
        }
    }

    /**
     * Encerra a conexão com o banco de dados.
     */
    public void desconectar() {
        try {
            this.conexao.desconectar();
            JOptionPane.showMessageDialog(
                    this.getGuiPrincipal(),
                    "Conexão com o banco de dados foi encerrada com sucesso.",
                    "Conexão com o SGBD",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            Logger.getLogger(CoPrincipal.class.getName())
                    .log(Level.SEVERE, "Erro ao encerrar a conexão.", ex);

            JOptionPane.showMessageDialog(
                    this.getGuiPrincipal(),
                    "A conexão com o banco de dados não foi encerrada com sucesso.",
                    "Conexão com o SGBD",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Cria as tabelas e os dados padrão do banco.
     */
    public void criarBancoDados() {
        BoEsquemaBD esquema = new BoEsquemaBD(this.getConexao());

        if (!esquema.criarTabelas()) {
            JOptionPane.showMessageDialog(
                    this.getGuiPrincipal(), esquema.getErro(),
                    "Criação do banco de dados", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!esquema.criarValoresDefault()) {
            JOptionPane.showMessageDialog(
                    this.getGuiPrincipal(), esquema.getErro(),
                    "Dados iniciais do banco", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(
                this.getGuiPrincipal(),
                "Banco de dados e valores iniciais criados com sucesso.",
                "Conexão com o SGBD",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Exclui as tabelas do banco de dados.
     */
    public void excluirBancoDados() {
        BoEsquemaBD esquema = new BoEsquemaBD(this.getConexao());

        if (!esquema.excluirTabelas()) {
            JOptionPane.showMessageDialog(
                    this.getGuiPrincipal(), esquema.getErro(),
                    "Exclusão do banco de dados", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(
                this.getGuiPrincipal(),
                "Banco de dados excluído com sucesso.",
                "Conexão com o SGBD",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public GuiResumoMensal getGuiResumoMensal() {
        return guiResumoMensal;
    }

    public GuiProduto getGuiProduto() {
        return guiProduto;
    }

    public GuiCliente getGuiCliente() {
        return guiCliente;
    }

    public GuiPrincipal getGuiPrincipal() {
        return guiPrincipal;
    }

    public GuiValores getGuiValores() {
        return guiValores;
    }

    public GuiConsumo getGuiConsumo() {
        return guiConsumo;
    }

    public GuiPagamento getGuiPagamento() {
        return guiPagamento;
    }

    public GuiSauna getGuiSauna() {
        return guiSauna;
    }

    public GuiAbertura getGuiAbertura() {
        return guiAbertura;
    }

    public GuiHorariosSquash getGuiHorariosSquash() {
        return guiHorariosSquash;
    }

    public GuiSquash getGuiSquash() {
        return guiSquash;
    }

    public GuiFichaCliente getGuiFichaCliente() {
        return guiFichaCliente;
    }

    public GuiFluxoCaixa getGuiFluxoCaixa() {
        return guiFluxoCaixa;
    }

    public GuiGerarMensalidades getGuiGerarMensalidades() {
        return guiGerarMensalidades;
    }

    private BoConexao getConexao() {
        return conexao;
    }
}
