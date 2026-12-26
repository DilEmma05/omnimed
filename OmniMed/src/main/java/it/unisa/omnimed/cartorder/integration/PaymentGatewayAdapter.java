package it.unisa.omnimed.cartorder.integration;

import java.math.BigDecimal;
import java.util.UUID;
import it.unisa.omnimed.cartorder.exception.PagamentoRifiutatoException;

public class PaymentGatewayAdapter implements IPaymentGateway {

    @Override
    public String addebita(int idPaziente, BigDecimal importo) throws PagamentoRifiutatoException {
        if (importo == null || importo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PagamentoRifiutatoException("Importo di pagamento non valido: " + importo);
        }
        return "TXN-" + UUID.randomUUID();
    }

    @Override
    public boolean rimborsa(int idOrdine, BigDecimal importo) throws PagamentoRifiutatoException {
        if (importo == null || importo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PagamentoRifiutatoException("Importo di rimborso non valido per ordine #" + idOrdine);
        }
        return true;
    }
}
