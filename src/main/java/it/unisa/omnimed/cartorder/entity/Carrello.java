package it.unisa.omnimed.cartorder.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Rappresenta il carrello virtuale persistente di un paziente.
 * Invariante OCL: idPaziente > 0, quantita > 0 per ogni voce, unicità del farmaco.
 */
public class Carrello {
    private int id;
    private int idPaziente;
    private List<VoceCarrello> voci;

    public Carrello(int id, int idPaziente) {
        if (idPaziente <= 0) {
            throw new IllegalArgumentException("idPaziente deve essere positivo.");
        }
        this.id = id;
        this.idPaziente = idPaziente;
        this.voci = new ArrayList<>();
    }

    /**
     * Aggiunge una voce al carrello. Se il farmaco è già presente, ne incrementa la quantità.
     *
     * @param farmaco farmaco da aggiungere
     * @param quantita numero di confezioni da aggiungere (> 0)
     */
    public void aggiungiVoce(Farmaco farmaco, int quantita) {
        if (farmaco == null) {
            throw new IllegalArgumentException("Il farmaco non può essere null.");
        }
        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità deve essere strettamente positiva.");
        }
        for (VoceCarrello voce : voci) {
            if (voce.getFarmaco().getId() == farmaco.getId()) {
                voce.setQuantita(voce.getQuantita() + quantita);
                return;
            }
        }
        voci.add(new VoceCarrello(0, farmaco, quantita));
    }

    /**
     * Aggiorna la quantità di un farmaco già presente nel carrello.
     *
     * @param idFarmaco identificativo del farmaco
     * @param quantita nuova quantità (> 0)
     */
    public void aggiornaVoce(int idFarmaco, int quantita) {
        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità deve essere strettamente positiva.");
        }
        for (VoceCarrello voce : voci) {
            if (voce.getFarmaco().getId() == idFarmaco) {
                voce.setQuantita(quantita);
                return;
            }
        }
    }

    /**
     * Rimuove la voce corrispondente al farmaco specificato.
     *
     * @param idFarmaco identificativo del farmaco da rimuovere
     */
    public void rimuoviVoce(int idFarmaco) {
        voci.removeIf(voce -> voce.getFarmaco().getId() == idFarmaco);
    }

    /**
     * Svuota completamente il carrello.
     */
    public void svuota() {
        voci.clear();
    }

    /**
     * Calcola il totale del carrello utilizzando aritmetica esatta BigDecimal.
     *
     * @return somma dei subtotali di tutte le voci
     */
    public BigDecimal calcolaTotale() {
        BigDecimal totale = BigDecimal.ZERO;
        for (VoceCarrello voce : voci) {
            totale = totale.add(voce.calcolaSubtotale());
        }
        return totale;
    }

    /**
     * Restituisce la quantità attualmente presente nel carrello per un dato farmaco.
     *
     * @param idFarmaco identificativo del farmaco
     * @return quantità presente, oppure 0 se assente
     */
    public int getQuantitaPerFarmaco(int idFarmaco) {
        for (VoceCarrello voce : voci) {
            if (voce.getFarmaco().getId() == idFarmaco) {
                return voce.getQuantita();
            }
        }
        return 0;
    }

    public int getId() {
        return id;
    }

    public int getIdPaziente() {
        return idPaziente;
    }

    public List<VoceCarrello> getVoci() {
        return Collections.unmodifiableList(voci);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carrello)) return false;
        Carrello carrello = (Carrello) o;
        return id == carrello.id && idPaziente == carrello.idPaziente;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, idPaziente);
    }

    @Override
    public String toString() {
        return "Carrello{" +
                "id=" + id +
                ", idPaziente=" + idPaziente +
                ", numVoci=" + voci.size() +
                ", totale=" + calcolaTotale() +
                '}';
    }
}