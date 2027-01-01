package logica;

import modelo.AlgoritmoReemplazo;

/**
 * FIFO: reemplaza la página que lleva más tiempo en memoria.
 * Un acierto NO modifica el orden de llegada.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class ReemplazoFIFO extends AlgoritmoBase {

    private int[] ordenIngreso;

    @Override
    public AlgoritmoReemplazo getTipo() {
        return AlgoritmoReemplazo.FIFO;
    }

    @Override
    protected void inicializar(int numeroMarcos) {
        ordenIngreso = new int[numeroMarcos];
    }

    @Override
    protected void anotarAcierto(int posicionMarco, int instante) {
        // En FIFO un acierto no cambia el orden de llegada.
    }

    @Override
    protected void anotarCarga(int posicionMarco, int instante) {
        ordenIngreso[posicionMarco] = instante;
    }

    @Override
    protected int seleccionarVictima(int[] marcos, int[] referencias, int instanteActual) {
        int victima = 0;
        for (int i = 1; i < marcos.length; i++) {
            if (ordenIngreso[i] < ordenIngreso[victima]) {
                victima = i;
            }
        }
        return victima;
    }
}