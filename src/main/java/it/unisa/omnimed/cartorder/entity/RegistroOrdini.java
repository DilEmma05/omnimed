package it.unisa.omnimed.cartorder.entity;

import java.util.List;
import it.unisa.omnimed.persistence.OrdineDAO;

/**
 * Componente applicativo che fornisce l'accesso collezionistico e le ricerche
 * aggregate sugli ordini appoggiandosi a OrdineDAO.
 */
public class RegistroOrdini {
    private final OrdineDAO ordineDAO;

    public RegistroOrdini(OrdineDAO ordineDAO) {
        this.ordineDAO = ordineDAO;
    }

    public Ordine registraOrdine(Ordine ordine) {
        return ordineDAO.salvaOrdine(ordine);
    }

    public Ordine trovaPerId(int idOrdine) {
        return ordineDAO.findById(idOrdine);
    }

    public List<Ordine> trovaPerPaziente(int idPaziente) {
        return ordineDAO.findByPaziente(idPaziente);
    }

    public List<Ordine> trovaDaGestire() {
        return ordineDAO.findDaGestire();
    }

    public void aggiornaOrdine(Ordine ordine) {
        ordineDAO.aggiornaStato(ordine);
    }

    public void rimuoviOrdine(int idOrdine) {
        ordineDAO.eliminaOrdine(idOrdine);
    }
}