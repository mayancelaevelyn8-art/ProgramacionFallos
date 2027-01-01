package logica;

import modelo.AlgoritmoReemplazo;

/**
 * Óptimo: reemplaza la página cuyo próximo uso está más lejano en la secuencia.
 * Si varias páginas no vuelven a usarse, se elige la de menor número de página.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class ReemplazoOptimo extends AlgoritmoBase {

    private static final int SIN_USO_FUTURO = Integer.MAX_VALUE;

    @Override
    public AlgoritmoReemplazo getTipo() {
        return AlgoritmoReemplazo.OPTIMO;
    }

    @Override
    protected void inicializar(int numeroMarcos) {
        // No necesita registro propio: consulta directamente las referencias futuras.
    }

    @Override
    protected void anotarAcierto(int posicionMarco, int instante) {
        // No se usa.
    }

    @Override
    protected void anotarCarga(int posicionMarco, int instante) {
        // No se usa.
    }

    @Override
    protected int seleccionarVictima(int[] marcos, int[] referencias, int instanteActual) {
        int victima = 0;
        int usoMasLejano = calcularProximoUso(marcos[0], referencias, instanteActual);
        for (int i = 1; i < marcos.length; i++) {
            int proximoUso = calcularProximoUso(marcos[i], referencias, instanteActual);
            boolean masLejano = proximoUso > usoMasLejano;
            boolean empateConMenorPagina = proximoUso == usoMasLejano && marcos[i] < marcos[victima];
            if (masLejano || empateConMenorPagina) {
                victima = i;
                usoMasLejano = proximoUso;
            }
        }
        return victima;
    }

    private int calcularProximoUso(int pagina, int[] referencias, int instanteActual) {
        for (int i = instanteActual + 1; i < referencias.length; i++) {
            if (referencias[i] == pagina) {
                return i;
            }
        }
        return SIN_USO_FUTURO;
    }
}