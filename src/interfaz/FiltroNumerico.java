package interfaz;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Impide escribir caracteres que no sean dígitos y limita la longitud del texto.
 *
 * @author Juan Coronel, Evelyn Mayancela
 */
public class FiltroNumerico extends DocumentFilter {

    private final int maximoDigitos;

    public FiltroNumerico(int maximoDigitos) {
        this.maximoDigitos = maximoDigitos;
    }

    @Override
    public void insertString(FilterBypass fb, int posicion, String texto, AttributeSet atributos)
            throws BadLocationException {
        if (esValido(fb, 0, texto)) {
            super.insertString(fb, posicion, texto, atributos);
        }
    }

    @Override
    public void replace(FilterBypass fb, int posicion, int longitud, String texto, AttributeSet atributos)
            throws BadLocationException {
        if (esValido(fb, longitud, texto)) {
            super.replace(fb, posicion, longitud, texto, atributos);
        }
    }

    private boolean esValido(FilterBypass fb, int longitudReemplazada, String texto) {
        if (texto == null || texto.isEmpty()) {
            return true;
        }
        if (!texto.matches("\\d+")) {
            return false;
        }
        int longitudResultante = fb.getDocument().getLength() - longitudReemplazada + texto.length();
        return longitudResultante <= maximoDigitos;
    }
}