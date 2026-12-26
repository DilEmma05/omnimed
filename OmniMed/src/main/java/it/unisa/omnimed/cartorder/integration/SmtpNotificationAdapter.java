package it.unisa.omnimed.cartorder.integration;

import it.unisa.omnimed.cartorder.entity.Ordine;

public class SmtpNotificationAdapter implements INotificationService {

    @Override
    public void inviaConfermaOrdine(int idPaziente, Ordine ordine) {
        System.out.println("[SMTP] Email di conferma inviata al paziente #" + idPaziente
                + " per ordine #" + ordine.getId() + " (Stato: " + ordine.getStato() + ")");
    }

    @Override
    public void inviaAggiornamentoStato(int idPaziente, Ordine ordine) {
        System.out.println("[SMTP] Email di aggiornamento inviata al paziente #" + idPaziente
                + " per ordine #" + ordine.getId() + " -> Nuovo stato: " + ordine.getStato());
    }
}
