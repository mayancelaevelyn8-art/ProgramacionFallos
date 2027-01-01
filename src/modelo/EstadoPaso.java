package modelo;

/**
 * Estado de la memoria después de procesar una referencia de la secuencia.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class EstadoPaso {

    /** Valor que representa un marco sin página cargada. */
    public static final int MARCO_VACIO = -1;

    private final int numeroPaso;
    private final int pagina;
    private final boolean fallo;
    private final int[] marcos;
    private final Integer paginaReemplazada;
    private final int fallosAcumulados;
    private final int aciertosAcumulados;

    public EstadoPaso(int numeroPaso, int pagina, boolean fallo, int[] marcos,
                          Integer paginaReemplazada, int fallosAcumulados, int aciertosAcumulados) {
        this.numeroPaso = numeroPaso;
        this.pagina = pagina;
        this.fallo = fallo;
        this.marcos = marcos.clone();
        this.paginaReemplazada = paginaReemplazada;
        this.fallosAcumulados = fallosAcumulados;
        this.aciertosAcumulados = aciertosAcumulados;
    }

    public int getNumeroPaso() {
        return numeroPaso;
    }

    public int getPagina() {
        return pagina;
    }

    public boolean isFallo() {
        return fallo;
    }

    public int[] getMarcos() {
        return marcos.clone();
    }

    /** Página que salió de memoria, o null si no hubo reemplazo (acierto o marco libre). */
    public Integer getPaginaReemplazada() {
        return paginaReemplazada;
    }

    public int getFallosAcumulados() {
        return fallosAcumulados;
    }

    public int getAciertosAcumulados() {
        return aciertosAcumulados;
    }
}