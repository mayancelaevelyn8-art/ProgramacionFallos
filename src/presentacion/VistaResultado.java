package presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import logica.EstudioBelady;
import modelo.ContrasteBelady;
import modelo.EstadoPaso;
import modelo.InformeEjecucion;

/**
 * Construye los componentes gráficos que muestran los resultados de la simulación:
 * tabla paso a paso, resumen con porcentajes y tabla comparativa de Belady.
 * No contiene lógica de los algoritmos.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class VistaResultado {

    private static final Locale LOCALE_ES = Locale.forLanguageTag("es-EC");
    private static final String TEXTO_VACIO = "–";
    private static final int ALTO_FILA = 24;
    private static final int ALTO_ENCABEZADO = 28;
    private static final int ALTO_BARRA_DESPLAZAMIENTO = 22;
    private static final int ANCHO_COLUMNA_ETIQUETA = 120;
    private static final int ANCHO_COLUMNA_PASO = 46;
    private static final int ESPACIO_ENTRE_BLOQUES = 10;
    private static final int MAX_COLUMNAS_SIN_BARRA = 14;
    private static final int FILAS_FIJAS = 4; // Resultado, Reemplaza, Fallos acum., Aciertos acum.

    private static final Color COLOR_FALLO = new Color(192, 0, 0);
    private static final Color COLOR_ACIERTO = new Color(46, 125, 50);
    private static final Color COLOR_REEMPLAZO = new Color(255, 224, 178);
    private static final Color COLOR_ETIQUETA = new Color(237, 237, 237);
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(90, 90, 90);

    // ------------------------------------------------------------------ vistas

    public JPanel crearVistaSimulacion(InformeEjecucion resultado, boolean soloFallos) {
        PanelVertical vista = new PanelVertical();
        vista.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        String titulo = resultado.getAlgoritmo().getDescripcion() + " con "
                + resultado.getNumeroMarcos() + " marcos";
        vista.add(crearBloqueSimulacion(resultado, soloFallos, titulo));
        return vista;
    }

    public JPanel crearVistaBelady(List<InformeEjecucion> simulaciones,
                                   List<ContrasteBelady> comparaciones, boolean soloFallos) {
        PanelVertical vista = new PanelVertical();
        vista.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        int marcosBase = simulaciones.get(0).getNumeroMarcos();
        for (int i = 0; i < simulaciones.size(); i++) {
            InformeEjecucion simulacion = simulaciones.get(i);
            String formula = i == 0 ? "k" : "k+" + i;
            String titulo = "Ejecución " + (i + 1) + " de " + simulaciones.size() + ": FIFO con "
                    + formula + " = " + simulacion.getNumeroMarcos() + " marcos (k = " + marcosBase + ")";
            vista.add(crearBloqueSimulacion(simulacion, soloFallos, titulo));
            vista.add(Box.createVerticalStrut(ESPACIO_ENTRE_BLOQUES));
        }
        vista.add(crearBloqueComparativo(simulaciones, comparaciones));
        return vista;
    }

    // ------------------------------------------------------ bloque de simulación

    private JPanel crearBloqueSimulacion(InformeEjecucion resultado, boolean soloFallos, String titulo) {
        PanelSeccion bloque = new PanelSeccion(new BorderLayout(0, 4));
        bloque.setBorder(BorderFactory.createTitledBorder(titulo));

        JLabel leyenda = new JLabel("F = fallo (rojo)   A = acierto (verde)   "
                + "Celda naranja = marco que cambió en ese fallo");
        leyenda.setFont(leyenda.getFont().deriveFont(Font.ITALIC, 11f));
        leyenda.setForeground(COLOR_TEXTO_SECUNDARIO);
        leyenda.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));

        bloque.add(leyenda, BorderLayout.NORTH);
        bloque.add(crearTablaPasos(resultado, soloFallos), BorderLayout.CENTER);
        bloque.add(crearAreaTexto(generarResumen(resultado)), BorderLayout.SOUTH);
        return bloque;
    }

    private JScrollPane crearTablaPasos(InformeEjecucion resultado, boolean soloFallos) {
        List<EstadoPaso> todos = resultado.getPasos();
        int numeroMarcos = resultado.getNumeroMarcos();

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < todos.size(); i++) {
            if (!soloFallos || todos.get(i).isFallo()) {
                indices.add(i);
            }
        }

        int columnas = indices.size() + 1;
        int filas = 1 + numeroMarcos + FILAS_FIJAS;
        String[] encabezados = new String[columnas];
        encabezados[0] = "Paso";
        String[][] datos = new String[filas][columnas];
        boolean[][] marcoCambiado = new boolean[columnas][numeroMarcos];
        List<EstadoPaso> pasosMostrados = new ArrayList<>();

        datos[0][0] = "Referencia";
        for (int m = 0; m < numeroMarcos; m++) {
            datos[1 + m][0] = "Marco " + (m + 1);
        }
        int filaResultado = 1 + numeroMarcos;
        datos[filaResultado][0] = "Resultado";
        datos[filaResultado + 1][0] = "Reemplaza";
        datos[filaResultado + 2][0] = "Fallos acum.";
        datos[filaResultado + 3][0] = "Aciertos acum.";

        for (int c = 0; c < indices.size(); c++) {
            int indiceGlobal = indices.get(c);
            EstadoPaso paso = todos.get(indiceGlobal);
            int[] marcos = paso.getMarcos();
            int[] anteriores = indiceGlobal == 0 ? null : todos.get(indiceGlobal - 1).getMarcos();
            pasosMostrados.add(paso);

            encabezados[c + 1] = String.valueOf(paso.getNumeroPaso());
            datos[0][c + 1] = String.valueOf(paso.getPagina());
            for (int m = 0; m < numeroMarcos; m++) {
                datos[1 + m][c + 1] = formatearMarco(marcos[m]);
                int previo = anteriores == null ? EstadoPaso.MARCO_VACIO : anteriores[m];
                marcoCambiado[c + 1][m] = paso.isFallo() && marcos[m] != previo;
            }
            datos[filaResultado][c + 1] = paso.isFallo() ? "F" : "A";
            datos[filaResultado + 1][c + 1] = paso.getPaginaReemplazada() == null
                    ? "" : String.valueOf(paso.getPaginaReemplazada());
            datos[filaResultado + 2][c + 1] = String.valueOf(paso.getFallosAcumulados());
            datos[filaResultado + 3][c + 1] = String.valueOf(paso.getAciertosAcumulados());
        }

        DefaultTableModel modelo = new DefaultTableModel(datos, encabezados) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(ALTO_FILA);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabla.setShowGrid(true);
        tabla.setGridColor(new Color(190, 190, 190));
        tabla.setRowSelectionAllowed(false);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class,
                new RenderizadorPasos(pasosMostrados, marcoCambiado, numeroMarcos));

        TableColumnModel modeloColumnas = tabla.getColumnModel();
        modeloColumnas.getColumn(0).setPreferredWidth(ANCHO_COLUMNA_ETIQUETA);
        for (int c = 1; c < columnas; c++) {
            modeloColumnas.getColumn(c).setPreferredWidth(ANCHO_COLUMNA_PASO);
        }

        JScrollPane desplazamiento = new JScrollPane(tabla);
        boolean puedeNecesitarBarra = columnas > MAX_COLUMNAS_SIN_BARRA;
        int alto = ALTO_ENCABEZADO + filas * ALTO_FILA + (puedeNecesitarBarra ? ALTO_BARRA_DESPLAZAMIENTO : 4);
        desplazamiento.setPreferredSize(new Dimension(200, alto));
        return desplazamiento;
    }

    private String generarResumen(InformeEjecucion resultado) {
        int total = resultado.getTotalReferencias();
        int fallos = resultado.getTotalFallos();
        int aciertos = resultado.getTotalAciertos();
        StringBuilder texto = new StringBuilder();
        texto.append("Estado final de los marcos: ")
                .append(formatearMarcosFinales(resultado.getMarcosFinales())).append('\n');
        texto.append(String.format(LOCALE_ES, "Total de referencias: %d%n", total).replace("\r", ""));
        texto.append(String.format(LOCALE_ES, "Total de fallos de página: %d%n", fallos).replace("\r", ""));
        texto.append(String.format(LOCALE_ES, "Total de aciertos: %d%n", aciertos).replace("\r", ""));
        texto.append(String.format(LOCALE_ES,
                "Porcentaje de fallos = fallos / referencias × 100 = %d / %d × 100 = %.2f %%%n",
                fallos, total, resultado.getPorcentajeFallos()).replace("\r", ""));
        texto.append(String.format(LOCALE_ES,
                "Porcentaje de aciertos = aciertos / referencias × 100 = %d / %d × 100 = %.2f %%",
                aciertos, total, resultado.getPorcentajeAciertos()));
        return texto.toString();
    }

    // ---------------------------------------------------- bloque comparativo Belady

    private JPanel crearBloqueComparativo(List<InformeEjecucion> simulaciones,
                                          List<ContrasteBelady> comparaciones) {
        PanelSeccion bloque = new PanelSeccion(new BorderLayout(0, 6));
        bloque.setBorder(BorderFactory.createTitledBorder(
                "Tabla comparativa y análisis de la anomalía de Belady"));

        String[] encabezados = {"Cantidad de marcos", "Total de fallos de página",
                "Variación respecto a la ejecución anterior", "¿Anomalía de Belady?"};
        String[][] datos = new String[simulaciones.size()][4];
        for (int i = 0; i < simulaciones.size(); i++) {
            InformeEjecucion simulacion = simulaciones.get(i);
            datos[i][0] = String.valueOf(simulacion.getNumeroMarcos());
            datos[i][1] = String.valueOf(simulacion.getTotalFallos());
            if (i == 0) {
                datos[i][2] = "— (ejecución inicial)";
                datos[i][3] = "—";
            } else {
                ContrasteBelady comparacion = comparaciones.get(i - 1);
                datos[i][2] = describirVariacion(comparacion.getVariacionFallos());
                datos[i][3] = comparacion.isAnomalia() ? "SÍ" : "No";
            }
        }

        DefaultTableModel modelo = new DefaultTableModel(datos, encabezados) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(ALTO_FILA);
        tabla.setRowSelectionAllowed(false);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class, new RenderizadorComparativo());

        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setPreferredSize(new Dimension(200,
                ALTO_ENCABEZADO + simulaciones.size() * ALTO_FILA + 4));

        bloque.add(desplazamiento, BorderLayout.CENTER);
        bloque.add(crearAreaTexto(generarConclusionBelady(comparaciones)), BorderLayout.SOUTH);
        return bloque;
    }

    private String describirVariacion(int variacion) {
        if (variacion > 0) {
            return "+" + variacion + " (aumentan)";
        }
        if (variacion < 0) {
            return variacion + " (disminuyen)";
        }
        return "0 (sin cambio)";
    }

    private String generarConclusionBelady(List<ContrasteBelady> comparaciones) {
        StringBuilder texto = new StringBuilder("Comparación de ejecuciones consecutivas:\n");
        for (ContrasteBelady c : comparaciones) {
            String valoracion;
            if (c.isAnomalia()) {
                valoracion = "ANOMALÍA DE BELADY (más marcos y más fallos)";
            } else if (c.getVariacionFallos() < 0) {
                valoracion = "los fallos disminuyen, comportamiento esperado";
            } else {
                valoracion = "los fallos no aumentan, no hay anomalía";
            }
            texto.append(String.format(LOCALE_ES, "• De %d a %d marcos: los fallos pasan de %d a %d → %s.%n",
                    c.getMarcosAnteriores(), c.getMarcosSiguientes(),
                    c.getFallosAnteriores(), c.getFallosSiguientes(), valoracion).replace("\r", ""));
        }
        texto.append('\n').append("Conclusión: ");
        if (EstudioBelady.hayAnomalia(comparaciones)) {
            texto.append("sí se observa la anomalía de Belady con esta secuencia: "
                    + "al aumentar la cantidad de marcos, FIFO produjo más fallos de página.");
        } else {
            texto.append("no se observa la anomalía de Belady con esta secuencia: "
                    + "al aumentar la cantidad de marcos, los fallos no aumentaron en ninguna comparación.");
        }
        return texto.toString();
    }

    // ------------------------------------------------------------------ utilidades

    private JTextArea crearAreaTexto(String contenido) {
        JTextArea area = new JTextArea(contenido);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(area.getFont().deriveFont(Font.PLAIN, 13f));
        area.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        return area;
    }

    private String formatearMarco(int pagina) {
        return pagina == EstadoPaso.MARCO_VACIO ? TEXTO_VACIO : String.valueOf(pagina);
    }

    private String formatearMarcosFinales(int[] marcos) {
        StringBuilder texto = new StringBuilder("[");
        for (int i = 0; i < marcos.length; i++) {
            if (i > 0) {
                texto.append(", ");
            }
            texto.append(formatearMarco(marcos[i]));
        }
        return texto.append("]").toString();
    }

    // ------------------------------------------------------------- renderizadores

    /** Colorea la tabla paso a paso: fallos en rojo, aciertos en verde y marcos cambiados en naranja. */
    private static class RenderizadorPasos extends DefaultTableCellRenderer {

        private final List<EstadoPaso> pasosMostrados;
        private final boolean[][] marcoCambiado;
        private final int numeroMarcos;

        RenderizadorPasos(List<EstadoPaso> pasosMostrados, boolean[][] marcoCambiado, int numeroMarcos) {
            this.pasosMostrados = pasosMostrados;
            this.marcoCambiado = marcoCambiado;
            this.numeroMarcos = numeroMarcos;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean enfoque, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBackground(Color.WHITE);
            setForeground(Color.BLACK);
            setFont(tabla.getFont().deriveFont(Font.PLAIN));

            if (columna == 0) {
                setBackground(COLOR_ETIQUETA);
                setHorizontalAlignment(SwingConstants.LEFT);
                setFont(tabla.getFont().deriveFont(Font.BOLD));
                return this;
            }
            EstadoPaso paso = pasosMostrados.get(columna - 1);
            boolean esFilaMarco = fila >= 1 && fila <= numeroMarcos;
            if (esFilaMarco && marcoCambiado[columna][fila - 1]) {
                setBackground(COLOR_REEMPLAZO);
                setFont(tabla.getFont().deriveFont(Font.BOLD));
            }
            if (fila == numeroMarcos + 1) {
                setForeground(paso.isFallo() ? COLOR_FALLO : COLOR_ACIERTO);
                setFont(tabla.getFont().deriveFont(Font.BOLD));
            }
            return this;
        }
    }

    /** Resalta en rojo las filas donde se detecta la anomalía de Belady. */
    private static class RenderizadorComparativo extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean enfoque, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setHorizontalAlignment(SwingConstants.CENTER);
            boolean anomalia = "SÍ".equals(String.valueOf(tabla.getValueAt(fila, 3)));
            setForeground(anomalia ? COLOR_FALLO : Color.BLACK);
            setBackground(anomalia ? new Color(253, 236, 236) : Color.WHITE);
            setFont(tabla.getFont().deriveFont(anomalia ? Font.BOLD : Font.PLAIN));
            return this;
        }
    }
}