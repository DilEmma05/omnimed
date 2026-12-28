package it.unisa.omnimed.cartorder.exception;

public class QuantitaNonDisponibileException extends Exception {
    private static final long serialVersionUID = 1L;

    public QuantitaNonDisponibileException() {
        super("Quantità richiesta non disponibile in magazzino.");
    }

    public QuantitaNonDisponibileException(String message) {
        super(message);
    }

    public QuantitaNonDisponibileException(String message, Throwable cause) {
        super(message, cause);
    }
}