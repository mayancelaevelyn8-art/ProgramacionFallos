package logica;

import modelo.AlgoritmoReemplazo;

/**
 * LRU: reemplaza la página que lleva más tiempo sin utilizarse.
 * Tanto una carga como un acierto actualizan el último uso de la página.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class ReemplazoLRU extends AlgoritmoBase {

    private int[] usoReciente;

    @Override
    public AlgoritmoReemplazo getTipo() {
        return AlgoritmoReemplazo.LRU;
    }

    @Override
    protected void inicializar(int numeroMarcos) {
        usoReciente = new int[numeroMarcos];
    }

    @Override
    protected void anotarAcierto(int posicionMarco, int instante) {
        usoReciente[posicionMarco] = instante;
    }

    @Override
    protected void anotarCarga(int posicionMarco, int instante) {
        usoReciente[posicionMarco] = instante;
    }

    @Override
    protected int seleccionarVictima(int[] marcos, int[] referencias, int instanteActual) {
        int victima = 0;
        for (int i = 1; i < marcos.length; i++) {
            if (usoReciente[i] < usoReciente[victima]) {
                victima = i;
            }
        }
        return victima;
    }
}