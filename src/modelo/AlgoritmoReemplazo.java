package modelo;

/**
 * Algoritmos de reemplazo de páginas soportados por el simulador.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public enum AlgoritmoReemplazo {
    FIFO("FIFO", "FIFO (First In, First Out)"),
    OPTIMO("OPT", "Óptimo (OPT)"),
    LRU("LRU", "LRU (Least Recently Used)");

    private final String nombreCorto;
    private final String descripcion;

    AlgoritmoReemplazo(String nombreCorto, String descripcion) {
        this.nombreCorto = nombreCorto;
        this.descripcion = descripcion;
    }

    public String getNombreCorto() {
        return nombreCorto;
    }

    public String getDescripcion() {
        return descripcion;
    }
}