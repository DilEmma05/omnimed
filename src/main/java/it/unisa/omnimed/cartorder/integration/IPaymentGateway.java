package it.unisa.omnimed.cartorder.integration;

import java.math.BigDecimal;
import it.unisa.omnimed.cartorder.exception.PagamentoRifiutatoException;

/**
 * Interfaccia boundary verso il gateway di pagamento esterno (HTTPS/REST).
 */
public interface IPaymentGateway {

    /**
     * Addebita l'importo indicato al paziente.
     *
     * @param idPaziente identificativo univoco del paziente
     * @param importo importo da addebitare
     * @return identificativo della transazione di pagamento
     * @throws PagamentoRifiutatoException se la transazione viene negata o va in timeout
     */
    String addebita(int idPaziente, BigDecimal importo) throws PagamentoRifiutatoException;

    /**
     * Effettua il rimborso di un ordine precedentemente pagato.
     *
     * @param idOrdine identificativo dell'ordine da rimborsare
     * @param importo importo da stornare
     * @return true se il rimborso va a buon fine
     * @throws PagamentoRifiutatoException se lo storno sul gateway fallisce
     */
    boolean rimborsa(int idOrdine, BigDecimal importo) throws PagamentoRifiutatoException;
}