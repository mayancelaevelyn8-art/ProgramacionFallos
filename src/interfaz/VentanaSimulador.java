package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;
import javax.swing.text.DefaultEditorKit;

import logica.EstudioBelady;
import logica.DatoNoValidoException;
import logica.CreadorAlgoritmos;
import logica.VerificadorDatos;
import modelo.ContrasteBelady;
import modelo.InformeEjecucion;
import modelo.AlgoritmoReemplazo;
import presentacion.VistaResultado;

/**
 * Ventana principal: recoge y valida los datos, delega la simulación en la capa lógica
 * y delega la construcción de las tablas en {@link VistaResultados}.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class VentanaSimulador extends JFrame {

    private static final int MAX_REFERENCIAS = 100;
    private static final int MAX_MARCOS = 20;
    private static final int MAX_DIGITOS_CANTIDAD = 3;
    private static final int MAX_DIGITOS_PAGINA = 6;
    private static final int COLUMNAS_CAMPOS = 5;
    private static final int ANCHO_PANEL_ENTRADA = 400;
    private static final String MENSAJE_INICIAL =
            "Ingrese los datos, seleccione un algoritmo y presione «Ejecutar» para ver la resolución paso a paso.";

    private final VistaResultado presentador = new VistaResultado();
    private final EstudioBelady analizadorBelady = new EstudioBelady();
    private final List<JTextField> camposReferencia = new ArrayList<>();
    private final Map<AlgoritmoReemplazo, JToggleButton> botonesAlgoritmo = new EnumMap<>(AlgoritmoReemplazo.class);
    private final ButtonGroup grupoAlgoritmos = new ButtonGroup();

    private final JTextField campoNumeroReferencias = new JTextField(5);
    private final JPanel panelCampos = new JPanel(new GridLayout(0, COLUMNAS_CAMPOS, 6, 4));
    private final JTextArea areaSecuencia = new JTextArea(3, 20);
    private final JTextField campoMarcos = new JTextField(5);
    private final JCheckBox casillaBelady =
            new JCheckBox("Analizar anomalía de Belady (k, k+1, k+2 y k+3)");
    private final JCheckBox casillaSoloFallos = new JCheckBox("Mostrar solo los pasos con fallo");
    private final JScrollPane desplazamientoResultados = new JScrollPane();

    private List<InformeEjecucion> ultimasSimulaciones = new ArrayList<>();
    private List<ContrasteBelady> ultimasComparaciones = new ArrayList<>();

    public VentanaSimulador() {
        super("Simulador de reemplazo de páginas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        construirInterfaz();
        setSize(1250, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------ construcción

    private void construirInterfaz() {
        getContentPane().setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane desplazamientoEntrada = new JScrollPane(crearPanelEntrada());
        desplazamientoEntrada.setBorder(BorderFactory.createEmptyBorder());
        desplazamientoEntrada.getVerticalScrollBar().setUnitIncrement(16);
        desplazamientoEntrada.setPreferredSize(new Dimension(ANCHO_PANEL_ENTRADA, 600));

        desplazamientoResultados.setBorder(BorderFactory.createTitledBorder("Resultados"));
        desplazamientoResultados.getVerticalScrollBar().setUnitIncrement(16);
        mostrarMensajeInicial();

        getContentPane().add(desplazamientoEntrada, BorderLayout.WEST);
        getContentPane().add(desplazamientoResultados, BorderLayout.CENTER);
    }

    private JPanel crearPanelEntrada() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Simulador de reemplazo de páginas");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 17f));
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        panel.add(titulo);

        agregarSeccion(panel, crearSeccionNumeroReferencias());
        agregarSeccion(panel, crearSeccionReferencias());
        agregarSeccion(panel, crearSeccionSecuencia());
        agregarSeccion(panel, crearSeccionMarcos());
        agregarSeccion(panel, crearSeccionAlgoritmo());
        agregarSeccion(panel, crearSeccionAcciones());
        return panel;
    }

    private void agregarSeccion(JPanel contenedor, JPanel seccion) {
        seccion.setAlignmentX(LEFT_ALIGNMENT);
        seccion.setMaximumSize(new Dimension(Integer.MAX_VALUE, seccion.getPreferredSize().height));
        contenedor.add(seccion);
        contenedor.add(javax.swing.Box.createVerticalStrut(6));
    }

    private JPanel crearSeccionNumeroReferencias() {
        JPanel seccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        seccion.setBorder(BorderFactory.createTitledBorder("1. Número total de referencias"));
        aplicarFiltroDigitos(campoNumeroReferencias, MAX_DIGITOS_CANTIDAD);
        campoNumeroReferencias.addActionListener(e -> generarCampos());
        JButton botonGenerar = new JButton("Generar campos");
        botonGenerar.addActionListener(e -> generarCampos());
        seccion.add(campoNumeroReferencias);
        seccion.add(botonGenerar);
        return seccion;
    }

    private JPanel crearSeccionReferencias() {
        JPanel seccion = new JPanel(new BorderLayout(0, 4));
        seccion.setBorder(BorderFactory.createTitledBorder("2. Referencias (enteros no negativos)"));

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(panelCampos, BorderLayout.NORTH);
        JScrollPane desplazamiento = new JScrollPane(contenedor);
        desplazamiento.setPreferredSize(new Dimension(300, 150));
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);

        JButton botonVerSecuencia = new JButton("Ver secuencia");
        botonVerSecuencia.addActionListener(e -> mostrarSecuencia());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pie.add(botonVerSecuencia);

        seccion.add(desplazamiento, BorderLayout.CENTER);
        seccion.add(pie, BorderLayout.SOUTH);
        return seccion;
    }

    private JPanel crearSeccionSecuencia() {
        JPanel seccion = new JPanel(new BorderLayout());
        seccion.setBorder(BorderFactory.createTitledBorder("3. Secuencia ingresada (verifíquela)"));
        areaSecuencia.setEditable(false);
        areaSecuencia.setLineWrap(true);
        areaSecuencia.setWrapStyleWord(true);
        areaSecuencia.setBackground(new Color(245, 245, 245));
        areaSecuencia.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        seccion.add(new JScrollPane(areaSecuencia), BorderLayout.CENTER);
        return seccion;
    }

    private JPanel crearSeccionMarcos() {
        JPanel seccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        seccion.setBorder(BorderFactory.createTitledBorder("4. Cantidad de marcos de memoria"));
        aplicarFiltroDigitos(campoMarcos, MAX_DIGITOS_CANTIDAD);
        seccion.add(campoMarcos);
        seccion.add(new JLabel("(entero positivo, máx. " + MAX_MARCOS + ")"));
        return seccion;
    }

    private JPanel crearSeccionAlgoritmo() {
        JPanel seccion = new JPanel();
        seccion.setLayout(new BoxLayout(seccion, BoxLayout.Y_AXIS));
        seccion.setBorder(BorderFactory.createTitledBorder("5. Seleccione el algoritmo"));

        JPanel botones = new JPanel(new GridLayout(1, 3, 6, 0));
        for (AlgoritmoReemplazo tipo : AlgoritmoReemplazo.values()) {
            JToggleButton boton = new JToggleButton(tipo.getNombreCorto());
            boton.setToolTipText(tipo.getDescripcion());
            boton.addActionListener(e -> alCambiarAlgoritmo());
            grupoAlgoritmos.add(boton);
            botonesAlgoritmo.put(tipo, boton);
            botones.add(boton);
        }
        botones.setAlignmentX(LEFT_ALIGNMENT);
        casillaBelady.setEnabled(false);
        casillaBelady.setAlignmentX(LEFT_ALIGNMENT);

        seccion.add(botones);
        seccion.add(javax.swing.Box.createVerticalStrut(4));
        seccion.add(casillaBelady);
        return seccion;
    }

    private JPanel crearSeccionAcciones() {
        JPanel seccion = new JPanel();
        seccion.setLayout(new BoxLayout(seccion, BoxLayout.Y_AXIS));
        seccion.setBorder(BorderFactory.createTitledBorder("6. Acciones"));

        JButton botonEjecutar = new JButton("Ejecutar");
        botonEjecutar.setFont(botonEjecutar.getFont().deriveFont(Font.BOLD));
        botonEjecutar.addActionListener(e -> ejecutar());
        JButton botonLimpiar = new JButton("Limpiar / nuevo ejercicio");
        botonLimpiar.addActionListener(e -> limpiar());

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        fila.add(botonEjecutar);
        fila.add(botonLimpiar);
        fila.setAlignmentX(LEFT_ALIGNMENT);

        casillaSoloFallos.setAlignmentX(LEFT_ALIGNMENT);
        casillaSoloFallos.addActionListener(e -> actualizarVistaResultados());

        seccion.add(fila);
        seccion.add(casillaSoloFallos);
        return seccion;
    }

    private void aplicarFiltroDigitos(JTextField campo, int maximoDigitos) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new FiltroNumerico(maximoDigitos));

        // Evita el pitido al borrar cuando no hay nada que borrar.
        Action borrar = campo.getActionMap().get(DefaultEditorKit.deletePrevCharAction);
        campo.getActionMap().put(DefaultEditorKit.deletePrevCharAction, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (campo.getCaretPosition() > 0 || campo.getSelectedText() != null) {
                    borrar.actionPerformed(e);
                }
            }
        });
    }

    // ----------------------------------------------------------------- acciones

    private void generarCampos() {
        try {
            int cantidad = VerificadorDatos.validarEnteroPositivo(
                    campoNumeroReferencias.getText(), "el número de referencias", MAX_REFERENCIAS);
            reconstruirCampos(cantidad);
            areaSecuencia.setText("");
            camposReferencia.get(0).requestFocusInWindow();
        } catch (DatoNoValidoException e) {
            mostrarAdvertencia(e.getMessage());
            campoNumeroReferencias.requestFocusInWindow();
        }
    }

    private void reconstruirCampos(int cantidad) {
        panelCampos.removeAll();
        camposReferencia.clear();
        for (int i = 1; i <= cantidad; i++) {
            JTextField campo = new JTextField(3);
            campo.setHorizontalAlignment(SwingConstants.CENTER);
            aplicarFiltroDigitos(campo, MAX_DIGITOS_PAGINA);
            campo.addActionListener(e -> campo.transferFocus());
            camposReferencia.add(campo);

            JLabel indice = new JLabel(String.valueOf(i), SwingConstants.CENTER);
            indice.setFont(indice.getFont().deriveFont(Font.PLAIN, 10f));
            indice.setForeground(Color.GRAY);
            JPanel celda = new JPanel(new BorderLayout());
            celda.add(indice, BorderLayout.NORTH);
            celda.add(campo, BorderLayout.CENTER);
            panelCampos.add(celda);
        }
        panelCampos.revalidate();
        panelCampos.repaint();
    }

    private void mostrarSecuencia() {
        try {
            leerReferencias();
        } catch (DatoNoValidoException e) {
            mostrarAdvertencia(e.getMessage());
        }
    }

    /** Valida las referencias, las muestra en pantalla y las devuelve en el orden ingresado. */
    private int[] leerReferencias() throws DatoNoValidoException {
        List<String> textos = new ArrayList<>();
        for (JTextField campo : camposReferencia) {
            textos.add(campo.getText());
        }
        int[] referencias = VerificadorDatos.validarSecuencia(textos);

        StringBuilder secuencia = new StringBuilder();
        for (int i = 0; i < referencias.length; i++) {
            if (i > 0) {
                secuencia.append(", ");
            }
            secuencia.append(referencias[i]);
        }
        areaSecuencia.setText(referencias.length + " referencias:\n" + secuencia);
        areaSecuencia.setCaretPosition(0);
        return referencias;
    }

    private void ejecutar() {
        try {
            int[] referencias = leerReferencias();
            int marcos = VerificadorDatos.validarEnteroPositivo(
                    campoMarcos.getText(), "la cantidad de marcos", MAX_MARCOS);
            AlgoritmoReemplazo algoritmo = obtenerAlgoritmoSeleccionado();

            ultimasSimulaciones = new ArrayList<>();
            ultimasComparaciones = new ArrayList<>();
            if (algoritmo == AlgoritmoReemplazo.FIFO && casillaBelady.isSelected()) {
                ultimasSimulaciones = analizadorBelady.ejecutarSimulaciones(referencias, marcos);
                ultimasComparaciones = analizadorBelady.compararConsecutivos(ultimasSimulaciones);
            } else {
                ultimasSimulaciones.add(CreadorAlgoritmos.crear(algoritmo).procesar(referencias, marcos));
            }
            actualizarVistaResultados();
        } catch (DatoNoValidoException e) {
            mostrarAdvertencia(e.getMessage());
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "Ocurrió un problema inesperado al ejecutar la simulación:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private AlgoritmoReemplazo obtenerAlgoritmoSeleccionado() throws DatoNoValidoException {
        for (Map.Entry<AlgoritmoReemplazo, JToggleButton> entrada : botonesAlgoritmo.entrySet()) {
            if (entrada.getValue().isSelected()) {
                return entrada.getKey();
            }
        }
        throw new DatoNoValidoException("Seleccione un algoritmo (FIFO, OPT o LRU) antes de ejecutar.");
    }

    private void alCambiarAlgoritmo() {
        boolean esFifo = botonesAlgoritmo.get(AlgoritmoReemplazo.FIFO).isSelected();
        casillaBelady.setEnabled(esFifo);
        if (!esFifo) {
            casillaBelady.setSelected(false);
        }
    }

    private void limpiar() {
        campoNumeroReferencias.setText("");
        panelCampos.removeAll();
        panelCampos.revalidate();
        panelCampos.repaint();
        camposReferencia.clear();
        areaSecuencia.setText("");
        campoMarcos.setText("");
        grupoAlgoritmos.clearSelection();
        casillaBelady.setSelected(false);
        casillaBelady.setEnabled(false);
        casillaSoloFallos.setSelected(false);
        ultimasSimulaciones = new ArrayList<>();
        ultimasComparaciones = new ArrayList<>();
        mostrarMensajeInicial();
        campoNumeroReferencias.requestFocusInWindow();
    }

    // --------------------------------------------------------------- resultados

    private void actualizarVistaResultados() {
        if (ultimasSimulaciones.isEmpty()) {
            return;
        }
        boolean soloFallos = casillaSoloFallos.isSelected();
        JPanel vista;
        if (ultimasComparaciones.isEmpty()) {
            vista = presentador.crearVistaSimulacion(ultimasSimulaciones.get(0), soloFallos);
        } else {
            vista = presentador.crearVistaBelady(ultimasSimulaciones, ultimasComparaciones, soloFallos);
        }
        desplazamientoResultados.setViewportView(vista);
        SwingUtilities.invokeLater(() -> desplazamientoResultados.getVerticalScrollBar().setValue(0));
    }

    private void mostrarMensajeInicial() {
        JLabel mensaje = new JLabel(MENSAJE_INICIAL, SwingConstants.CENTER);
        mensaje.setForeground(Color.GRAY);
        desplazamientoResultados.setViewportView(mensaje);
    }

    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Dato no válido", JOptionPane.PLAIN_MESSAGE);
    }
}