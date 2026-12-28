package it.unisa.omnimed.cartorder.exception;

public class StatoOrdineNonValidoException extends Exception {
    private static final long serialVersionUID = 1L;

    public StatoOrdineNonValidoException() {
        super("Transizione di stato dell'ordine non valida.");
    }

    public StatoOrdineNonValidoException(String message) {
        super(message);
    }

    public StatoOrdineNonValidoException(String message, Throwable cause) {
        super(message, cause);
    }
}