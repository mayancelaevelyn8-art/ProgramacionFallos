package programacionfallos;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import interfaz.VentanaSimulador;

/**
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class ProgramacionFallos {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Si falla, se usa el aspecto por defecto de Swing.
            }
            new VentanaSimulador().setVisible(true);
        });
    }
}
