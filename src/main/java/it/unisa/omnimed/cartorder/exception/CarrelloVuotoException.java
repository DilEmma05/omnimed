package it.unisa.omnimed.cartorder.exception;

public class CarrelloVuotoException extends Exception {
    private static final long serialVersionUID = 1L;

    public CarrelloVuotoException() {
        super("Il carrello è vuoto.");
    }

    public CarrelloVuotoException(String message) {
        super(message);
    }

    public CarrelloVuotoException(String message, Throwable cause) {
        super(message, cause);
    }
}