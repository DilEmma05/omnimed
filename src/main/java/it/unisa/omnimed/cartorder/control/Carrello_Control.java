package it.unisa.omnimed.cartorder.control;

import it.unisa.omnimed.cartorder.entity.Carrello;
import it.unisa.omnimed.cartorder.entity.Farmaco;
import it.unisa.omnimed.cartorder.exception.QuantitaNonDisponibileException;
import it.unisa.omnimed.persistence.IDataPersistence;

/**
 * Controllore applicativo per la gestione del carrello virtuale del paziente.
 * Coordina le operazioni tramite CarrelloDAO e FarmacoDAO esposti da IDataPersistence.
 */
public class Carrello_Control {
    private final IDataPersistence dataPersistence;

    /**
     * Costruisce il controllore iniettando il gestore della persistenza.
     *
     * @param dataPersistence interfaccia di accesso ai DAO del sottosistema DataPersistence
     */
    public Carrello_Control(IDataPersistence dataPersistence) {
        if (dataPersistence == null) {
            throw new IllegalArgumentException("dataPersistence non può essere null.");
        }
        this.dataPersistence = dataPersistence;
    }

    /**
     * Aggiunge una quantità di un farmaco al carrello del paziente, verificandone la disponibilità.
     *
     * @param idPaziente identificativo univoco del paziente (strettamente positivo)
     * @param idFarmaco identificativo univoco del farmaco (strettamente positivo)
     * @param quantita numero di confezioni richieste (strettamente positivo)
     * @throws QuantitaNonDisponibileException se la quantità non è valida, il farmaco non esiste o la giacenza è insufficiente
     */
    public void aggiungiAlCarrello(int idPaziente, int idFarmaco, int quantita)
            throws QuantitaNonDisponibileException {
        if (idPaziente <= 0) {
            throw new IllegalArgumentException("idPaziente deve essere strettamente positivo.");
        }
        if (idFarmaco <= 0) {
            throw new IllegalArgumentException("idFarmaco deve essere strettamente positivo.");
        }
        if (quantita <= 0) {
            throw new QuantitaNonDisponibileException("La quantità richiesta deve essere maggiore di zero.");
        }

        Farmaco farmaco = dataPersistence.getFarmacoDAO().findById(idFarmaco);
        if (farmaco == null) {
            throw new QuantitaNonDisponibileException("Farmaco con id " + idFarmaco + " non trovato.");
        }

        Carrello carrello = recuperaOCreaCarrello(idPaziente);
        int quantitaCorrente = carrello.getQuantitaPerFarmaco(idFarmaco);
        int nuovaQuantitaTotale = quantitaCorrente + quantita;

        if (!farmaco.haDisponibilita(nuovaQuantitaTotale)) {
            throw new QuantitaNonDisponibileException(
                    "Giacenza insufficiente per il farmaco " + farmaco.getNome()
                            + ". Disponibili: " + farmaco.getQuantitaDisponibile()
                            + ", richiesti in totale: " + nuovaQuantitaTotale);
        }

        carrello.aggiungiVoce(farmaco, quantita);
        dataPersistence.getCarrelloDAO().save(carrello);
    }

    /**
     * Aggiorna la quantità di un farmaco già presente nel carrello del paziente.
     *
     * @param idPaziente identificativo univoco del paziente (strettamente positivo)
     * @param idFarmaco identificativo del farmaco nel carrello (strettamente positivo)
     * @param quantita nuova quantità richiesta (strettamente positiva)
     * @throws QuantitaNonDisponibileException se la quantità è <= 0, il farmaco non esiste o la giacenza è insufficiente
     */
    public void aggiornaQuantita(int idPaziente, int idFarmaco, int quantita)
            throws QuantitaNonDisponibileException {
        if (idPaziente <= 0) {
            throw new IllegalArgumentException("idPaziente deve essere strettamente positivo.");
        }
        if (idFarmaco <= 0) {
            throw new IllegalArgumentException("idFarmaco deve essere strettamente positivo.");
        }
        if (quantita <= 0) {
            throw new QuantitaNonDisponibileException("La quantità deve essere maggiore di zero.");
        }

        Farmaco farmaco = dataPersistence.getFarmacoDAO().findById(idFarmaco);
        if (farmaco == null || !farmaco.haDisponibilita(quantita)) {
            throw new QuantitaNonDisponibileException(
                    "Giacenza insufficiente o farmaco non trovato (id: " + idFarmaco + ").");
        }

        Carrello carrello = recuperaOCreaCarrello(idPaziente);
        carrello.aggiornaVoce(idFarmaco, quantita);
        dataPersistence.getCarrelloDAO().save(carrello);
    }

    /**
     * Rimuove un farmaco specifico dal carrello del paziente.
     *
     * @param idPaziente identificativo univoco del paziente (strettamente positivo)
     * @param idFarmaco identificativo del farmaco da rimuovere (strettamente positivo)
     */
    public void rimuoviDalCarrello(int idPaziente, int idFarmaco) {
        if (idPaziente <= 0 || idFarmaco <= 0) {
            throw new IllegalArgumentException("idPaziente e idFarmaco devono essere strettamente positivi.");
        }

        Carrello carrello = dataPersistence.getCarrelloDAO().findByPaziente(idPaziente);
        if (carrello != null) {
            carrello.rimuoviVoce(idFarmaco);
            dataPersistence.getCarrelloDAO().save(carrello);
        }
    }

    /**
     * Elimina tutte le voci presenti nel carrello del paziente.
     *
     * @param idPaziente identificativo univoco del paziente (strettamente positivo)
     */
    public void svuotaCarrello(int idPaziente) {
        if (idPaziente <= 0) {
            throw new IllegalArgumentException("idPaziente deve essere strettamente positivo.");
        }

        Carrello carrello = dataPersistence.getCarrelloDAO().findByPaziente(idPaziente);
        if (carrello != null) {
            carrello.svuota();
            dataPersistence.getCarrelloDAO().save(carrello);
        }
    }

    /**
     * Restituisce il carrello corrente del paziente completo delle voci.
     *
     * @param idPaziente identificativo univoco del paziente (strettamente positivo)
     * @return il Carrello associato al paziente (nuovo se non ancora persistito)
     */
    public Carrello visualizzaCarrello(int idPaziente) {
        if (idPaziente <= 0) {
            throw new IllegalArgumentException("idPaziente deve essere strettamente positivo.");
        }
        return recuperaOCreaCarrello(idPaziente);
    }

    private Carrello recuperaOCreaCarrello(int idPaziente) {
        Carrello carrello = dataPersistence.getCarrelloDAO().findByPaziente(idPaziente);
        if (carrello == null) {
            carrello = new Carrello(0, idPaziente);
        }
        return carrello;
    }
}