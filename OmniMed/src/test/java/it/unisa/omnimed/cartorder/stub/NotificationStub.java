package it.unisa.omnimed.cartorder.stub;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import it.unisa.omnimed.cartorder.entity.Ordine;
import it.unisa.omnimed.cartorder.integration.INotificationService;

public class NotificationStub implements INotificationService {

    private final List<String> notificheInviate = new ArrayList<>();

    @Override
    public void inviaConfermaOrdine(int idPaziente, Ordine ordine) {
        notificheInviate.add("CONFERMA_ORDINE|paziente=" + idPaziente
                + "|ordine=" + ordine.getId()
                + "|stato=" + ordine.getStato());
    }

    @Override
    public void inviaAggiornamentoStato(int idPaziente, Ordine ordine) {
        notificheInviate.add("AGGIORNAMENTO_STATO|paziente=" + idPaziente
                + "|ordine=" + ordine.getId()
                + "|stato=" + ordine.getStato());
    }

    public List<String> getNotificheInviate() {
        return Collections.unmodifiableList(notificheInviate);
    }

    public void reset() {
        notificheInviate.clear();
    }
}
