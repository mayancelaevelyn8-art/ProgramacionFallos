package logica;

import modelo.AlgoritmoReemplazo;

/**
 * Crea el simulador correspondiente al algoritmo elegido por el usuario.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public final class CreadorAlgoritmos {

    private CreadorAlgoritmos() {
    }

    public static AlgoritmoBase crear(AlgoritmoReemplazo tipo) {
        switch (tipo) {
            case FIFO:
                return new ReemplazoFIFO();
            case OPTIMO:
                return new ReemplazoOptimo();
            case LRU:
                return new ReemplazoLRU();
            default:
                throw new IllegalArgumentException("Algoritmo no soportado: " + tipo);
        }
    }
}
