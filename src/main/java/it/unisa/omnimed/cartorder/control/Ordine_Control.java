package it.unisa.omnimed.cartorder.control;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import it.unisa.omnimed.cartorder.entity.Carrello;
import it.unisa.omnimed.cartorder.entity.Farmaco;
import it.unisa.omnimed.cartorder.entity.Ordine;
import it.unisa.omnimed.cartorder.entity.RegistroOrdini;
import it.unisa.omnimed.cartorder.entity.Ricetta;
import it.unisa.omnimed.cartorder.entity.StatoOrdine;
import it.unisa.omnimed.cartorder.entity.VoceCarrello;
import it.unisa.omnimed.cartorder.entity.VoceOrdine;
import it.unisa.omnimed.cartorder.exception.CarrelloVuotoException;
import it.unisa.omnimed.cartorder.exception.PagamentoRifiutatoException;
import it.unisa.omnimed.cartorder.exception.QuantitaNonDisponibileException;
import it.unisa.omnimed.cartorder.exception.RicettaObbligatoriaException;
import it.unisa.omnimed.cartorder.exception.ServizioSSNNonDisponibileException;
import it.unisa.omnimed.cartorder.exception.StatoOrdineNonValidoException;
import it.unisa.omnimed.cartorder.integration.INotificationService;
import it.unisa.omnimed.cartorder.integration.IPaymentGateway;
import it.unisa.omnimed.cartorder.integration.IPrescriptionValidation;
import it.unisa.omnimed.persistence.IDataPersistence;

/**
 * Controllore applicativo per la gestione del ciclo di vita degli ordini:
 * checkout transazionale, convalida ricetta SSN, avanzamento stato e annullamento.
 */
public class Ordine_Control {
    private final IDataPersistence dataPersistence;
    private final RegistroOrdini registroOrdini;
    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IPrescriptionValidation prescriptionValidation;

    /**
     * Costruisce il controllore iniettando tutte le dipendenze necessarie (DAO e boundary esterni).
     */
    public Ordine_Control(IDataPersistence dataPersistence,
                          RegistroOrdini registroOrdini,
                          IPaymentGateway paymentGateway,
                          INotificationService notificationService,
                          IPrescriptionValidation prescriptionValidation) {
        if (dataPersistence == null || registroOrdini == null || paymentGateway == null
                || notificationService == null || prescriptionValidation == null) {
            throw new IllegalArgumentException("Tutte le dipendenze di Ordine_Control devono essere non null.");
        }
        this.dataPersistence = dataPersistence;
        this.registroOrdini = registroOrdini;
        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
        this.prescriptionValidation = prescriptionValidation;
    }

    /**
     * Converte il carrello del paziente in un nuovo Ordine, gestendo pagamento e scarico giacenze.
     *
     * @param idPaziente identificativo del paziente
     * @param ricetta ricetta medica associata (obbligatoria se presenti farmaci etici)
     * @return l'ordine creato e persistito
     */
    public Ordine creaOrdine(int idPaziente, Ricetta ricetta)
            throws CarrelloVuotoException, QuantitaNonDisponibileException,
                   RicettaObbligatoriaException, PagamentoRifiutatoException {
        if (idPaziente <= 0) {
            throw new IllegalArgumentException("idPaziente deve essere strettamente positivo.");
        }

        Carrello carrello = dataPersistence.getCarrelloDAO().findByPaziente(idPaziente);
        if (carrello == null || carrello.getVoci().isEmpty()) {
            throw new CarrelloVuotoException("Impossibile creare un ordine: il carrello è vuoto.");
        }

        boolean contieneEtici = false;
        List<VoceOrdine> vociOrdine = new ArrayList<>();
        List<Farmaco> farmaciAggiornati = new ArrayList<>();

        // 1. Verifica disponibilità aggiornata e prepara le voci con prezzo congelato
        for (VoceCarrello voceCarrello : carrello.getVoci()) {
            Farmaco farmaco = dataPersistence.getFarmacoDAO().findById(voceCarrello.getFarmaco().getId());
            if (farmaco == null || !farmaco.haDisponibilita(voceCarrello.getQuantita())) {
                throw new QuantitaNonDisponibileException(
                        "Giacenza insufficiente per il farmaco: " + voceCarrello.getFarmaco().getNome());
            }
            if ("Etico".equalsIgnoreCase(farmaco.getTipologia())) {
                contieneEtici = true;
            }
            vociOrdine.add(new VoceOrdine(0, farmaco, voceCarrello.getQuantita(), farmaco.getPrezzoUnitario()));
            farmaciAggiornati.add(farmaco);
        }

        // 2. Controllo obbligatorietà ricetta per farmaci etici
        if (contieneEtici && ricetta == null) {
            throw new RicettaObbligatoriaException(
                    "Il carrello contiene farmaci etici: è obbligatorio fornire una ricetta valida (NRE).");
        }

        // 3. Determina lo stato iniziale e crea l'ordine
        StatoOrdine statoIniziale = contieneEtici
                ? StatoOrdine.IN_ATTESA_DI_VALIDAZIONE
                : StatoOrdine.APPROVATO;
        Ordine ordine = new Ordine(idPaziente, vociOrdine, ricetta, statoIniziale);

        // 4. Addebito tramite gateway di pagamento esterno (se fallisce, nessuna giacenza viene scalata)
        BigDecimal totale = ordine.calcolaTotale();
        paymentGateway.addebita(idPaziente, totale);

        // 5. Scala le giacenze in magazzino
        for (int i = 0; i < vociOrdine.size(); i++) {
            Farmaco farmaco = farmaciAggiornati.get(i);
            int quantita = vociOrdine.get(i).getQuantita();
            farmaco.decrementaQuantita(quantita);
            dataPersistence.getFarmacoDAO().update(farmaco);
        }

        // 6. Persiste l'ordine (e aggiorna l'FK idOrdine sulla ricetta se presente)
        Ordine ordineSalvato = registroOrdini.registraOrdine(ordine);
        if (ricetta != null) {
            ricetta.setIdOrdine(ordineSalvato.getId());
            dataPersistence.getRicettaDAO().save(ricetta);
        }

        // 7. Svuota il carrello e invia notifica email
        carrello.svuota();
        dataPersistence.getCarrelloDAO().save(carrello);
        notificationService.inviaConfermaOrdine(idPaziente, ordineSalvato);

        return ordineSalvato;
    }

    /**
     * Registra l'esito della verifica del farmacista sulla ricetta associata all'ordine.
     * Se il servizio SSN è irraggiungibile, lo stato dell'ordine non viene modificato.
     */
    public void convalidaRicetta(int idOrdine, int idFarmacista, boolean esito)
            throws StatoOrdineNonValidoException, ServizioSSNNonDisponibileException {
        if (idOrdine <= 0 || idFarmacista <= 0) {
            throw new IllegalArgumentException("idOrdine e idFarmacista devono essere strettamente positivi.");
        }

        Ordine ordine = registroOrdini.trovaPerId(idOrdine);
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine con id " + idOrdine + " non trovato.");
        }
        if (!ordine.richiedeValidazioneRicetta() || ordine.getRicetta() == null) {
            throw new StatoOrdineNonValidoException(
                    "L'ordine " + idOrdine + " non è in attesa di validazione ricetta.");
        }

        String codiceNRE = ordine.getRicetta().getCodiceNRE();

        // Chiamata esterna al servizio SSN: se solleva ServizioSSNNonDisponibileException,
        // l'esecuzione si interrompe e l'ordine resta in IN_ATTESA_DI_VALIDAZIONE.
        boolean validaSSN = prescriptionValidation.verificaRicettaNRE(codiceNRE);
        boolean esitoFinale = esito && validaSSN;

        StatoOrdine nuovoStato = esitoFinale ? StatoOrdine.APPROVATO : StatoOrdine.NON_APPROVATO;
        ordine.transizionaStato(nuovoStato);
        ordine.setIdFarmacista(idFarmacista);
        ordine.getRicetta().setStato(esitoFinale ? "Validata" : "Rifiutata");

        if (esitoFinale) {
            prescriptionValidation.registrazioneErogazioneNRE(codiceNRE, idOrdine);
        } else {
            // Se la ricetta viene rifiutata, ripristina le giacenze
            ripristinaGiacenze(ordine);
        }

        dataPersistence.getRicettaDAO().update(ordine.getRicetta());
        registroOrdini.aggiornaOrdine(ordine);
        notificationService.inviaAggiornamentoStato(ordine.getIdPaziente(), ordine);
    }

    /**
     * Aggiorna lo stato operativo dell'ordine utilizzando una stringa (compatibile con l'SDD).
     */
    public void aggiornaStatoOrdine(int idOrdine, String stato) throws StatoOrdineNonValidoException {
        StatoOrdine nuovoStato = StatoOrdine.fromDbValue(stato);
        if (nuovoStato == null) {
            throw new StatoOrdineNonValidoException("Stato ordine non riconosciuto: " + stato);
        }
        aggiornaStatoOrdine(idOrdine, nuovoStato);
    }

    /**
     * Aggiorna lo stato operativo dell'ordine (es. PRONTO_PER_IL_RITIRO, CONSEGNATO).
     */
    public void aggiornaStatoOrdine(int idOrdine, StatoOrdine nuovoStato) throws StatoOrdineNonValidoException {
        if (idOrdine <= 0) {
            throw new IllegalArgumentException("idOrdine deve essere strettamente positivo.");
        }
        Ordine ordine = registroOrdini.trovaPerId(idOrdine);
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine con id " + idOrdine + " non trovato.");
        }

        ordine.transizionaStato(nuovoStato);
        registroOrdini.aggiornaOrdine(ordine);
        notificationService.inviaAggiornamentoStato(ordine.getIdPaziente(), ordine);
    }

    /**
     * Forza l'annullamento di un ordine, ripristina le giacenze e avvia il rimborso.
     */
    public void annullaOrdine(int idOrdine) throws StatoOrdineNonValidoException, PagamentoRifiutatoException {
        if (idOrdine <= 0) {
            throw new IllegalArgumentException("idOrdine deve essere strettamente positivo.");
        }
        Ordine ordine = registroOrdini.trovaPerId(idOrdine);
        if (ordine == null) {
            throw new IllegalArgumentException("Ordine con id " + idOrdine + " non trovato.");
        }
        if (ordine.getStato() == StatoOrdine.CONSEGNATO) {
            throw new StatoOrdineNonValidoException("Impossibile annullare un ordine già consegnato.");
        }

        paymentGateway.rimborsa(idOrdine, ordine.getTotale());
        ripristinaGiacenze(ordine);
        registroOrdini.rimuoviOrdine(idOrdine);
        notificationService.inviaAggiornamentoStato(ordine.getIdPaziente(), ordine);
    }

    /**
     * Recupera lo storico degli ordini effettuati da un paziente.
     */
    public List<Ordine> consultaStoricoOrdini(int idPaziente) {
        if (idPaziente <= 0) {
            throw new IllegalArgumentException("idPaziente deve essere strettamente positivo.");
        }
        return registroOrdini.trovaPerPaziente(idPaziente);
    }

    /**
     * Recupera gli ordini in attesa di validazione o da evadere per la dashboard farmacista.
     */
    public List<Ordine> recuperaOrdiniDaGestire() {
        return registroOrdini.trovaDaGestire();
    }

    private void ripristinaGiacenze(Ordine ordine) {
        for (VoceOrdine voce : ordine.getVociOrdine()) {
            Farmaco farmaco = dataPersistence.getFarmacoDAO().findById(voce.getFarmaco().getId());
            if (farmaco != null) {
                farmaco.incrementaQuantita(voce.getQuantita());
                dataPersistence.getFarmacoDAO().update(farmaco);
            }
        }
    }
}