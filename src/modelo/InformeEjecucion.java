package modelo;

import java.util.Collections;
import java.util.List;

/**
 * Resultado completo de ejecutar un algoritmo sobre una secuencia de referencias.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class InformeEjecucion {

    private final AlgoritmoReemplazo algoritmo;
    private final int numeroMarcos;
    private final int[] referencias;
    private final List<EstadoPaso> pasos;

    public InformeEjecucion(AlgoritmoReemplazo algoritmo, int numeroMarcos, int[] referencias,
                               List<EstadoPaso> pasos) {
        this.algoritmo = algoritmo;
        this.numeroMarcos = numeroMarcos;
        this.referencias = referencias.clone();
        this.pasos = Collections.unmodifiableList(pasos);
    }

    public AlgoritmoReemplazo getAlgoritmo() {
        return algoritmo;
    }

    public int getNumeroMarcos() {
        return numeroMarcos;
    }

    public int[] getReferencias() {
        return referencias.clone();
    }

    public List<EstadoPaso> getPasos() {
        return pasos;
    }

    public int getTotalReferencias() {
        return referencias.length;
    }

    public int getTotalFallos() {
        return pasos.isEmpty() ? 0 : pasos.get(pasos.size() - 1).getFallosAcumulados();
    }

    public int getTotalAciertos() {
        return pasos.isEmpty() ? 0 : pasos.get(pasos.size() - 1).getAciertosAcumulados();
    }

    public double getPorcentajeFallos() {
        return calcularPorcentaje(getTotalFallos());
    }

    public double getPorcentajeAciertos() {
        return calcularPorcentaje(getTotalAciertos());
    }

    public int[] getMarcosFinales() {
        if (pasos.isEmpty()) {
            int[] vacios = new int[numeroMarcos];
            java.util.Arrays.fill(vacios, EstadoPaso.MARCO_VACIO);
            return vacios;
        }
        return pasos.get(pasos.size() - 1).getMarcos();
    }

    private double calcularPorcentaje(int cantidad) {
        return referencias.length == 0 ? 0.0 : cantidad * 100.0 / referencias.length;
    }
}