package logica;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import modelo.EstadoPaso;
import modelo.InformeEjecucion;
import modelo.AlgoritmoReemplazo;

/**
 * Esqueleto común de los algoritmos de reemplazo de páginas.
 *
 * <p>
 * Procesa las referencias de izquierda a derecha con los marcos inicialmente
 * vacíos. Cada algoritmo solo define cómo elegir la víctima y qué información
 * debe registrar. Una página nueva ocupa siempre el primer marco libre; al
 * reemplazar, ocupa el marco de la víctima (igual que al resolver el ejercicio
 * a mano).</p>
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public abstract class AlgoritmoBase {

    public abstract AlgoritmoReemplazo getTipo();

    /**
     * Prepara el registro interno del algoritmo antes de cada simulación.
     */
    protected abstract void inicializar(int numeroMarcos);

    /**
     * Se invoca cuando la página solicitada ya estaba en el marco indicado.
     */
    protected abstract void anotarAcierto(int posicionMarco, int instante);

    /**
     * Se invoca cuando una página nueva se carga en el marco indicado.
     */
    protected abstract void anotarCarga(int posicionMarco, int instante);

    /**
     * Devuelve la posición del marco cuya página será reemplazada.
     */
    protected abstract int seleccionarVictima(int[] marcos, int[] referencias, int instanteActual);

    public InformeEjecucion procesar(int[] referencias, int numeroMarcos) {
        if (referencias == null || referencias.length == 0) {
            throw new IllegalArgumentException("La secuencia de referencias no puede estar vacía.");
        }
        if (numeroMarcos < 1) {
            throw new IllegalArgumentException("La cantidad de marcos debe ser un entero positivo.");
        }

        inicializar(numeroMarcos);
        int[] marcos = new int[numeroMarcos];
        Arrays.fill(marcos, EstadoPaso.MARCO_VACIO);
        List<EstadoPaso> pasos = new ArrayList<>();
        int fallos = 0;
        int aciertos = 0;

        for (int instante = 0; instante < referencias.length; instante++) {
            int pagina = referencias[instante];
            int posicion = localizarPagina(marcos, pagina);
            boolean fallo = posicion < 0;
            Integer paginaReemplazada = null;

            if (fallo) {
                fallos++;
                int destino = localizarMarcoVacio(marcos);
                if (destino < 0) {
                    destino = seleccionarVictima(marcos, referencias, instante);
                    paginaReemplazada = marcos[destino];
                }
                marcos[destino] = pagina;
                anotarCarga(destino, instante);
            } else {
                aciertos++;
                anotarAcierto(posicion, instante);
            }
            pasos.add(new EstadoPaso(instante + 1, pagina, fallo, marcos,
                    paginaReemplazada, fallos, aciertos));
        }
        return new InformeEjecucion(getTipo(), numeroMarcos, referencias, pasos);
    }

    private int localizarPagina(int[] marcos, int pagina) {
        for (int i = 0; i < marcos.length; i++) {
            if (marcos[i] == pagina) {
                return i;
            }
        }
        return -1;
    }

    private int localizarMarcoVacio(int[] marcos) {
        return localizarPagina(marcos, EstadoPaso.MARCO_VACIO);
    }
}
