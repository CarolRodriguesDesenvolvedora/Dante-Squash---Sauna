package dante;

import model.bo.bd.UnidadeDeTrabalho;
import dao.bd.DaoEsquema;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

/** CT-04/05: banco real, commit e recuperação da mesma sessão. Docker obrigatório. */
@Testcontainers
class PostgresEsquemaTest extends PostgresFixture {
    @Container static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");
    @Override PostgreSQLContainer<?> postgres() { return POSTGRES; }

    @Test void ct04_criaEsquemaEConfirmaDadosReservados() throws Exception {
        assertEquals(0, consultar("select count(*) from information_schema.tables where table_schema='public'"));
        criarBanco();
        assertEquals(8, consultar("select count(*) from information_schema.tables where table_schema='public'"));
        assertEquals(5, consultar("select count(*) from produtos where codigo in (0,1,-1,-2,-3)"));
        assertEquals(1, consultar("select count(*) from clientes where codigo=0 and nome='Cliente Sauna'"));
        // Recriação também deve funcionar quando as tabelas existem.
        new DaoEsquema(dao).excluirTabelas();
        criarBanco();
        assertEquals(5, consultar("select count(*) from produtos"));
    }

    @Test void ct05_chaveEstrangeiraRealDesfazOperacaoEPermiteNovaGravacao() throws Exception {
        criarBanco();
        assertFalse(conexao.getAutoCommit());
        UnidadeDeTrabalho unidade = new UnidadeDeTrabalho(dao);
        AtomicReference<SQLException> falha = new AtomicReference<>();
        assertFalse(unidade.executar(() -> {
            inserirCliente(10, "Deve sofrer rollback");
            try {
                executar("insert into consumos values (999,10022026,1,1,1,20,false)");
            } catch (SQLException ex) {
                falha.set(ex);
                throw ex;
            }
            return true;
        }));
        assertNotNull(falha.get());
        assertEquals("23503", falha.get().getSQLState()); // foreign_key_violation
        assertTrue(falha.get().getMessage().contains("fk_consumos"));
        assertFalse(dao.isTransacaoAberta());
        assertEquals(0, consultar("select count(*) from clientes where codigo=10"));
        assertEquals(0, consultar("select count(*) from consumos"));
        assertTrue(unidade.executar(() -> { inserirCliente(11, "Cliente válido"); return true; }), unidade.getErro());
        assertEquals(1, consultar("select count(*) from clientes where codigo=11"));
    }
}
