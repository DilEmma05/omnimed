package it.unisa.omnimed.cartorder.exception;

public class ServizioSSNNonDisponibileException extends Exception {
    private static final long serialVersionUID = 1L;

    public ServizioSSNNonDisponibileException() {
        super("Servizio SSN temporaneamente non disponibile.");
    }

    public ServizioSSNNonDisponibileException(String message) {
        super(message);
    }

    public ServizioSSNNonDisponibileException(String message, Throwable cause) {
        super(message, cause);
    }
}