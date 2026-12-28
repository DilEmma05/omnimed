package it.unisa.omnimed.cartorder.exception;

public class RicettaObbligatoriaException extends Exception {
    private static final long serialVersionUID = 1L;

    public RicettaObbligatoriaException() {
        super("Il carrello contiene farmaci etici.");
    }
    
    public RicettaObbligatoriaException(String message) {
        super(message);
    }

    public RicettaObbligatoriaException(String message, Throwable cause) {
        super(message, cause);
    }
}