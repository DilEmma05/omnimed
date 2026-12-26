package it.unisa.omnimed.cartorder.service;

import java.util.List;
import it.unisa.omnimed.cartorder.entity.Carrello;
import it.unisa.omnimed.cartorder.entity.Ordine;
import it.unisa.omnimed.cartorder.exception.CarrelloVuotoException;
import it.unisa.omnimed.cartorder.exception.OrdineNonTrovatoException;
import it.unisa.omnimed.cartorder.exception.PagamentoRifiutatoException;
import it.unisa.omnimed.cartorder.exception.QuantitaNonDisponibileException;
import it.unisa.omnimed.cartorder.exception.ServizioSSNNonDisponibileException;
import it.unisa.omnimed.cartorder.exception.StatoOrdineNonValidoException;
import it.unisa.omnimed.prescription.entity.Ricetta;

public interface ICartOrderService {

    void aggiungiAlCarrello(int idPaziente, int idFarmaco, int quantita)
            throws QuantitaNonDisponibileException;

    void aggiornaQuantita(int idPaziente, int idFarmaco, int quantita)
            throws QuantitaNonDisponibileException;

    void rimuoviDalCarrello(int idPaziente, int idFarmaco);

    void svuotaCarrello(int idPaziente);

    Carrello visualizzaCarrello(int idPaziente);

    Ordine creaOrdine(int idPaziente, Ricetta ricetta)
            throws CarrelloVuotoException, QuantitaNonDisponibileException, PagamentoRifiutatoException;

    void convalidaRicetta(int idOrdine, int idFarmacista, boolean esito)
            throws OrdineNonTrovatoException, StatoOrdineNonValidoException, ServizioSSNNonDisponibileException;

    void aggiornaStatoOrdine(int idOrdine, String stato)
            throws OrdineNonTrovatoException, StatoOrdineNonValidoException;

    void annullaOrdine(int idOrdine)
            throws OrdineNonTrovatoException, StatoOrdineNonValidoException, PagamentoRifiutatoException;

    List<Ordine> consultaStoricoOrdini(int idPaziente);

    List<Ordine> recuperaOrdiniDaGestire();
}
