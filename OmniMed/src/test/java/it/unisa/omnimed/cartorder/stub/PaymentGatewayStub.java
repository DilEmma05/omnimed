package it.unisa.omnimed.cartorder.stub;

import java.math.BigDecimal;
import java.util.UUID;
import it.unisa.omnimed.cartorder.exception.PagamentoRifiutatoException;
import it.unisa.omnimed.cartorder.integration.IPaymentGateway;

public class PaymentGatewayStub implements IPaymentGateway {

    private boolean rifiutaAddebito = false;
    private boolean rifiutaRimborso = false;
    private int numeroAddebitiRiusciti = 0;
    private int numeroRimborsiRiusciti = 0;
    private BigDecimal ultimoImportoRimborsato = BigDecimal.ZERO;

    public void setRifiutaAddebito(boolean rifiutaAddebito) {
        this.rifiutaAddebito = rifiutaAddebito;
    }

    public void setRifiutaRimborso(boolean rifiutaRimborso) {
        this.rifiutaRimborso = rifiutaRimborso;
    }

    public int getNumeroAddebitiRiusciti() {
        return numeroAddebitiRiusciti;
    }

    public int getNumeroRimborsiRiusciti() {
        return numeroRimborsiRiusciti;
    }

    public BigDecimal getUltimoImportoRimborsato() {
        return ultimoImportoRimborsato;
    }

    public void reset() {
        this.rifiutaAddebito = false;
        this.rifiutaRimborso = false;
        this.numeroAddebitiRiusciti = 0;
        this.numeroRimborsiRiusciti = 0;
        this.ultimoImportoRimborsato = BigDecimal.ZERO;
    }

    @Override
    public String addebita(int idPaziente, BigDecimal importo) throws PagamentoRifiutatoException {
        if (rifiutaAddebito) {
            throw new PagamentoRifiutatoException(
                    "Transazione rifiutata dal gateway per il paziente #" + idPaziente);
        }
        numeroAddebitiRiusciti++;
        return "STUB-TXN-" + UUID.randomUUID();
    }

    @Override
    public boolean rimborsa(int idOrdine, BigDecimal importo) throws PagamentoRifiutatoException {
        if (rifiutaRimborso) {
            throw new PagamentoRifiutatoException(
                    "Rimborso rifiutato dal gateway per l'ordine #" + idOrdine);
        }
        numeroRimborsiRiusciti++;
        ultimoImportoRimborsato = importo;
        return true;
    }
}
