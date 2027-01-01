package logica;

import java.util.ArrayList;
import java.util.List;

import modelo.ContrasteBelady;
import modelo.InformeEjecucion;

/**
 * Ejecuta FIFO con k, k+1, k+2 y k+3 marcos sobre la misma secuencia
 * y compara los resultados consecutivos para detectar la anomalía de Belady.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class EstudioBelady {

    /** Cantidad de ejecuciones adicionales (k+1, k+2 y k+3). */
    public static final int INCREMENTOS_ANALIZADOS = 3;

    private final AlgoritmoBase simuladorFifo = new ReemplazoFIFO();

    public List<InformeEjecucion> ejecutarSimulaciones(int[] referencias, int marcosIniciales) {
        List<InformeEjecucion> simulaciones = new ArrayList<>();
        for (int incremento = 0; incremento <= INCREMENTOS_ANALIZADOS; incremento++) {
            simulaciones.add(simuladorFifo.procesar(referencias, marcosIniciales + incremento));
        }
        return simulaciones;
    }

    public List<ContrasteBelady> compararConsecutivos(List<InformeEjecucion> simulaciones) {
        List<ContrasteBelady> comparaciones = new ArrayList<>();
        for (int i = 1; i < simulaciones.size(); i++) {
            InformeEjecucion anterior = simulaciones.get(i - 1);
            InformeEjecucion siguiente = simulaciones.get(i);
            comparaciones.add(new ContrasteBelady(
                    anterior.getNumeroMarcos(), anterior.getTotalFallos(),
                    siguiente.getNumeroMarcos(), siguiente.getTotalFallos()));
        }
        return comparaciones;
    }

    public static boolean hayAnomalia(List<ContrasteBelady> comparaciones) {
        for (ContrasteBelady comparacion : comparaciones) {
            if (comparacion.isAnomalia()) {
                return true;
            }
        }
        return false;
    }
}