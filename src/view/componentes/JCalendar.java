package view.componentes;

import java.awt.Component;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;

//Substituto simples do componente JCalendar (biblioteca que não veio no zip).

@SuppressWarnings({"rawtypes", "unchecked"})
public class JCalendar extends JComboBox {

    private static final int DIAS = 365;
    private boolean pronto = false;

    public JCalendar() {
        this(true);
    }

    public JCalendar(boolean selecionarHoje) {
        super();
        DefaultComboBoxModel modelo = new DefaultComboBoxModel();
        Calendar inicio = Calendar.getInstance();
        zerarHora(inicio);
        inicio.add(Calendar.DAY_OF_MONTH, -DIAS);
        Object hoje = null;
        for (int i = 0; i <= 2 * DIAS; i++) {
            Calendar dia = (Calendar) inicio.clone();
            dia.add(Calendar.DAY_OF_MONTH, i);
            modelo.addElement(dia);
            if (i == DIAS) {
                hoje = dia;
            }
        }
        super.setModel(modelo);
        if (selecionarHoje) {
            modelo.setSelectedItem(hoje);
        }
        setMaximumRowCount(10);
        setRenderer(new DefaultListCellRenderer() {
            private final SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

            @Override
            public Component getListCellRendererComponent(JList list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                if (value instanceof Calendar) {
                    value = formato.format(((Calendar) value).getTime());
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        pronto = true;
    }

    // o código gerado pelo NetBeans troca o modelo por "Item 1, Item 2..."; ignorado aqui
    @Override
    public void setModel(javax.swing.ComboBoxModel modelo) {
        if (!pronto) {
            super.setModel(modelo);
        }
    }

    private static void zerarHora(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }
}