package logica;

/**
 * Se lanza cuando un dato ingresado por el usuario no cumple las validaciones.
 * El mensaje está pensado para mostrarse directamente en la interfaz.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class DatoNoValidoException extends Exception {

    public DatoNoValidoException(String mensaje) {
        super(mensaje);
    }
}
