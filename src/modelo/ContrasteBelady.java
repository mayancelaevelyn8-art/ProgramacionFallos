package modelo;

/**
 * Comparación entre dos ejecuciones consecutivas de FIFO con distinta cantidad de marcos.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class ContrasteBelady {

    private final int marcosAnteriores;
    private final int fallosAnteriores;
    private final int marcosSiguientes;
    private final int fallosSiguientes;

    public ContrasteBelady(int marcosAnteriores, int fallosAnteriores,
                             int marcosSiguientes, int fallosSiguientes) {
        this.marcosAnteriores = marcosAnteriores;
        this.fallosAnteriores = fallosAnteriores;
        this.marcosSiguientes = marcosSiguientes;
        this.fallosSiguientes = fallosSiguientes;
    }

    public int getMarcosAnteriores() {
        return marcosAnteriores;
    }

    public int getFallosAnteriores() {
        return fallosAnteriores;
    }

    public int getMarcosSiguientes() {
        return marcosSiguientes;
    }

    public int getFallosSiguientes() {
        return fallosSiguientes;
    }

    /** Diferencia de fallos: positivo si aumentaron al agregar marcos. */
    public int getVariacionFallos() {
        return fallosSiguientes - fallosAnteriores;
    }

    /** Hay anomalía cuando con más marcos se producen más fallos. */
    public boolean isAnomalia() {
        return getVariacionFallos() > 0;
    }
}