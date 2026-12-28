package it.unisa.omnimed.cartorder.integration;

import it.unisa.omnimed.cartorder.exception.ServizioSSNNonDisponibileException;

/**
 * Interfaccia boundary verso il sottosistema PrescriptionValidationSubsystem (SSN).
 * Espone le operazioni di verifica e registrazione delle ricette NRE.
 */
public interface IPrescriptionValidation {

    /**
     * Interroga l'endpoint esterno del Servizio Sanitario Nazionale per verificare
     * validità, scadenza e intestatario della ricetta.
     *
     * @param codiceNRE codice alfanumerico di 15 caratteri della ricetta dematerializzata
     * @return true se la ricetta risulta valida e approvata, false altrimenti
     * @throws ServizioSSNNonDisponibileException se il servizio SSN è irraggiungibile o in timeout
     */
    boolean verificaRicettaNRE(String codiceNRE) throws ServizioSSNNonDisponibileException;

    /**
     * Comunica al portale SSN l'avvenuta dispensazione della ricetta associata all'ordine.
     *
     * @param codiceNRE codice NRE della ricetta erogata
     * @param idOrdine identificativo dell'ordine associato
     * @return true se la registrazione va a buon fine
     * @throws ServizioSSNNonDisponibileException se il servizio SSN è irraggiungibile o in timeout
     */
    boolean registrazioneErogazioneNRE(String codiceNRE, int idOrdine) throws ServizioSSNNonDisponibileException;
}