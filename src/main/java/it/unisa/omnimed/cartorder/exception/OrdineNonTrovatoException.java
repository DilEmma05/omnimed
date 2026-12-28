package it.unisa.omnimed.cartorder.exception;

public class OrdineNonTrovatoException extends Exception {
    private static final long serialVersionUID = 1L;

    public OrdineNonTrovatoException() {
        super("Ordine non trovato.");
    }

    public OrdineNonTrovatoException(String message) {
        super(message);
    }

    public OrdineNonTrovatoException(String message, Throwable cause) {
        super(message, cause);
    }
}