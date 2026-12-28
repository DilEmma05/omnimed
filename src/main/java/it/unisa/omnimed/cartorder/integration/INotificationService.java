package it.unisa.omnimed.cartorder.integration;

import it.unisa.omnimed.cartorder.entity.Ordine;

/**
 * Interfaccia boundary verso il server di notifica email (SMTP).
 */
public interface INotificationService {

    /**
     * Invia la conferma dell'ordine al paziente.
     *
     * @param idPaziente identificativo univoco del paziente
     * @param ordine ordine confermato
     */
    void inviaConfermaOrdine(int idPaziente, Ordine ordine);

    /**
     * Invia un aggiornamento di stato relativo all'ordine del paziente.
     *
     * @param idPaziente identificativo univoco del paziente
     * @param ordine ordine aggiornato
     */
    void inviaAggiornamentoStato(int idPaziente, Ordine ordine);
}