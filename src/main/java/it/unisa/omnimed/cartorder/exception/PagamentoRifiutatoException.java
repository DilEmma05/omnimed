package it.unisa.omnimed.cartorder.exception;

public class PagamentoRifiutatoException extends Exception {
    private static final long serialVersionUID = 1L;

    public PagamentoRifiutatoException() {
        super("Pagamento rifiutato dal gateway.");
    }

    public PagamentoRifiutatoException(String message) {
        super(message);
    }

    public PagamentoRifiutatoException(String message, Throwable cause) {
        super(message, cause);
    }
}