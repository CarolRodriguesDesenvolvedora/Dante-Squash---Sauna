package dante;

import dao.bd.ConsultaJdbc;
import dao.servicos.DaoHorariosSquash;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import model.bo.bd.BoConexao;
import model.bo.servicos.BoHorarioSquash;
import model.vo.bd.Consulta;
import model.vo.cadastros.VoCliente;
import model.vo.servicos.VoHorarioSquash;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Regressão dos adaptadores introduzidos para atender CT-06. */
class RefatoracaoCamadasTest {
    @Test void consultaJdbcExibeDadosSemVazarResultSetParaBo() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        ResultSetMetaData meta = mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(meta);
        when(meta.getColumnCount()).thenReturn(2);
        when(meta.getColumnLabel(1)).thenReturn("codigo");
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("codigo")).thenReturn(7);
        when(rs.getString("nome")).thenReturn("Cliente");
        Consulta consulta = new ConsultaJdbc(rs);
        assertEquals(2, consulta.getColumnCount());
        assertEquals("codigo", consulta.getColumnLabel(1));
        assertTrue(consulta.next());
        assertEquals(7, consulta.getInt("codigo"));
        assertEquals("Cliente", consulta.getString("nome"));
        assertFalse(consulta.next());
    }

    @Test void boNaoSubstituiReservaExistenteSemConsentimento() throws Exception {
        VoHorarioSquash vo = new VoHorarioSquash(1, 1, "18:00", true);
        ArrayList<VoCliente> clientes = new ArrayList<>();
        clientes.add(new VoCliente(10, "Cliente"));
        vo.setClientes(clientes);
        DaoHorariosSquash dao = mock(DaoHorariosSquash.class);
        when(dao.existeCodigo()).thenReturn(true);
        BoHorarioSquash bo = new BoHorarioSquash(vo, new BoConexao(), dao);
        assertFalse(bo.salvar());
        assertTrue(bo.getErro().contains("confirmacao necessaria"));
        verify(dao, never()).excluir();
        verify(dao, never()).salvar(true);
    }

    @Test void boPermiteSubstituirReservaComConsentimentoExplicito() throws Exception {
        VoHorarioSquash vo = new VoHorarioSquash(1, 1, "18:00", true);
        ArrayList<VoCliente> clientes = new ArrayList<>();
        clientes.add(new VoCliente(10, "Cliente"));
        vo.setClientes(clientes);
        DaoHorariosSquash dao = mock(DaoHorariosSquash.class);
        when(dao.existeCodigo()).thenReturn(true);
        when(dao.excluir()).thenReturn(true);
        when(dao.salvar(true)).thenReturn(true);
        BoHorarioSquash bo = new BoHorarioSquash(vo, new BoConexao(), dao);
        bo.setSubstituirReserva(true);
        assertTrue(bo.salvar());
        verify(dao).excluir();
        verify(dao).salvar(true);
        assertFalse(bo.salvar()); // consentimento não pode ser reutilizado
    }
}
