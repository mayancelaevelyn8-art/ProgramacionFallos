package presentacion;

import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/**
 * Panel vertical que se ajusta al ancho del área visible de un JScrollPane,
 * de modo que solo aparezca la barra de desplazamiento vertical.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class PanelVertical extends JPanel implements Scrollable {

    private static final int INCREMENTO_UNITARIO = 20;

    public PanelVertical() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle area, int orientacion, int direccion) {
        return INCREMENTO_UNITARIO;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle area, int orientacion, int direccion) {
        return area.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}