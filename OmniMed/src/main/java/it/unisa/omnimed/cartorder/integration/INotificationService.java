package it.unisa.omnimed.cartorder.integration;

import it.unisa.omnimed.cartorder.entity.Ordine;

public interface INotificationService {

    void inviaConfermaOrdine(int idPaziente, Ordine ordine);

    void inviaAggiornamentoStato(int idPaziente, Ordine ordine);
}
