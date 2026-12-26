package it.unisa.omnimed.cartorder.service;

import java.util.List;
import it.unisa.omnimed.cartorder.control.Carrello_Control;
import it.unisa.omnimed.cartorder.control.Ordine_Control;
import it.unisa.omnimed.cartorder.entity.Carrello;
import it.unisa.omnimed.cartorder.entity.Ordine;
import it.unisa.omnimed.cartorder.exception.CarrelloVuotoException;
import it.unisa.omnimed.cartorder.exception.OrdineNonTrovatoException;
import it.unisa.omnimed.cartorder.exception.PagamentoRifiutatoException;
import it.unisa.omnimed.cartorder.exception.QuantitaNonDisponibileException;
import it.unisa.omnimed.cartorder.exception.ServizioSSNNonDisponibileException;
import it.unisa.omnimed.cartorder.exception.StatoOrdineNonValidoException;
import it.unisa.omnimed.prescription.entity.Ricetta;

public class CartOrderFacade implements ICartOrderService {

    private final Carrello_Control carrelloControl;
    private final Ordine_Control ordineControl;

    public CartOrderFacade(Carrello_Control carrelloControl, Ordine_Control ordineControl) {
        this.carrelloControl = carrelloControl;
        this.ordineControl = ordineControl;
    }

    @Override
    public void aggiungiAlCarrello(int idPaziente, int idFarmaco, int quantita)
            throws QuantitaNonDisponibileException {
        carrelloControl.aggiungiAlCarrello(idPaziente, idFarmaco, quantita);
    }

    @Override
    public void aggiornaQuantita(int idPaziente, int idFarmaco, int quantita)
            throws QuantitaNonDisponibileException {
        carrelloControl.aggiornaQuantita(idPaziente, idFarmaco, quantita);
    }

    @Override
    public void rimuoviDalCarrello(int idPaziente, int idFarmaco) {
        carrelloControl.rimuoviDalCarrello(idPaziente, idFarmaco);
    }

    @Override
    public void svuotaCarrello(int idPaziente) {
        carrelloControl.svuotaCarrello(idPaziente);
    }

    @Override
    public Carrello visualizzaCarrello(int idPaziente) {
        return carrelloControl.visualizzaCarrello(idPaziente);
    }

    @Override
    public Ordine creaOrdine(int idPaziente, Ricetta ricetta)
            throws CarrelloVuotoException, QuantitaNonDisponibileException, PagamentoRifiutatoException {
        return ordineControl.creaOrdine(idPaziente, ricetta);
    }

    @Override
    public void convalidaRicetta(int idOrdine, int idFarmacista, boolean esito)
            throws OrdineNonTrovatoException, StatoOrdineNonValidoException, ServizioSSNNonDisponibileException {
        ordineControl.convalidaRicetta(idOrdine, idFarmacista, esito);
    }

    @Override
    public void aggiornaStatoOrdine(int idOrdine, String stato)
            throws OrdineNonTrovatoException, StatoOrdineNonValidoException {
        ordineControl.aggiornaStatoOrdine(idOrdine, stato);
    }

    @Override
    public void annullaOrdine(int idOrdine)
            throws OrdineNonTrovatoException, StatoOrdineNonValidoException, PagamentoRifiutatoException {
        ordineControl.annullaOrdine(idOrdine);
    }

    @Override
    public List<Ordine> consultaStoricoOrdini(int idPaziente) {
        return ordineControl.consultaStoricoOrdini(idPaziente);
    }

    @Override
    public List<Ordine> recuperaOrdiniDaGestire() {
        return ordineControl.recuperaOrdiniDaGestire();
    }
}
