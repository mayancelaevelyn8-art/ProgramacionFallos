package logica;

import java.util.List;

/**
 * Validaciones de los datos de entrada, independientes de la interfaz gráfica.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public final class VerificadorDatos {

    private VerificadorDatos() {
    }

    /**
     * Valida un entero positivo (mayor que cero) no superior a {@code maximo}.
     *
     * @param nombreCampo texto que describe el campo, por ejemplo "la cantidad de marcos"
     */
    public static int validarEnteroPositivo(String texto, String nombreCampo, int maximo)
            throws DatoNoValidoException {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new DatoNoValidoException("Falta indicar " + nombreCampo + ".");
        }
        if (!limpio.matches("\\d+")) {
            throw new DatoNoValidoException("Para " + nombreCampo
                    + " solo se aceptan números enteros positivos (sin letras, decimales ni signos).");
        }
        int valor;
        try {
            valor = Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new DatoNoValidoException("El valor ingresado para " + nombreCampo
                    + " es demasiado grande. El máximo permitido es " + maximo + ".");
        }
        if (valor < 1) {
            throw new DatoNoValidoException("Para " + nombreCampo + " ingrese un entero mayor que cero.");
        }
        if (valor > maximo) {
            throw new DatoNoValidoException("Para " + nombreCampo + " el máximo permitido es " + maximo + ".");
        }
        return valor;
    }

    /**
     * Valida el identificador de una página: entero no negativo.
     *
     * @param posicion número de la referencia (empezando en 1), usado en los mensajes
     */
    public static int validarPagina(String texto, int posicion) throws DatoNoValidoException {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new DatoNoValidoException("La referencia " + posicion
                    + " está vacía. Ingrese un número entero no negativo (0, 1, 2, ...).");
        }
        if (!limpio.matches("\\d+")) {
            throw new DatoNoValidoException("La referencia " + posicion + " (\"" + limpio
                    + "\") no es válida. Solo se aceptan enteros no negativos (0, 1, 2, ...).");
        }
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new DatoNoValidoException("La referencia " + posicion + " es demasiado grande.");
        }
    }

    /** Valida todas las referencias conservando el orden de ingreso. */
    public static int[] validarSecuencia(List<String> textos) throws DatoNoValidoException {
        if (textos == null || textos.isEmpty()) {
            throw new DatoNoValidoException(
                    "Primero indique el número de referencias y genere los campos para ingresarlas.");
        }
        int[] referencias = new int[textos.size()];
        for (int i = 0; i < textos.size(); i++) {
            referencias[i] = validarPagina(textos.get(i), i + 1);
        }
        return referencias;
    }
}