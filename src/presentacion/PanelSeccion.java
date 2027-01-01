package presentacion;

import java.awt.Dimension;
import java.awt.LayoutManager;

import javax.swing.JPanel;

/**
 * Panel que ocupa todo el ancho disponible pero solo la altura que necesita,
 * para apilarlo dentro de un BoxLayout vertical.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class PanelSeccion extends JPanel {

    public PanelSeccion(LayoutManager layout) {
        super(layout);
        setAlignmentX(LEFT_ALIGNMENT);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}