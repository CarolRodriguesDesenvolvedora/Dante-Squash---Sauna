package dante;

import database.DaoConectarBD;
import database.DaoEsquema;
import database.BoConexao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.PostgreSQLContainer;
import java.sql.*;

/** Banco descartável; nunca usa a configuração PostgreSQL do aplicativo. */
abstract class PostgresFixture {
    Connection conexao;
    DaoConectarBD dao;
    BoConexao boConexao;

    abstract PostgreSQLContainer<?> postgres();

    Connection abrir() throws SQLException {
        PostgreSQLContainer<?> p = postgres();
        return DriverManager.getConnection(p.getJdbcUrl(), p.getUsername(), p.getPassword());
    }

    @BeforeEach void conectarBanco() throws Exception {
        conexao = abrir();
        conexao.setAutoCommit(false);
        dao = new DaoConectarBD(conexao);
        boConexao = new BoConexao(dao);
        new DaoEsquema(dao).excluirTabelas();
    }

    void criarBanco() throws Exception {
        DaoEsquema esquema = new DaoEsquema(dao);
        esquema.criarTabelas();
        esquema.inserirValoresDefault();
    }

    void executar(String sql) throws SQLException {
        try (Statement st = conexao.createStatement()) { st.executeUpdate(sql); }
    }

    void inserirCliente(int codigo, String nome) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement("insert into clientes values (?, '', ?, '', '')")) {
            ps.setInt(1, codigo); ps.setString(2, nome); ps.executeUpdate();
        }
    }

    /** Consulta por outra sessão: comprova que o dado foi efetivamente confirmado. */
    double consultar(String sql) throws SQLException {
        try (Connection leitura = abrir(); Statement st = leitura.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (!rs.next()) throw new AssertionError("Consulta sem resultado: " + sql);
            return rs.getDouble(1);
        }
    }

    @AfterEach void fecharBanco() throws SQLException {
        if (conexao != null) conexao.close();
    }
}
