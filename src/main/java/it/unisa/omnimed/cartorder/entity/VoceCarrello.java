package it.unisa.omnimed.cartorder.entity;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Rappresenta una singola riga prodotto-quantità all'interno del Carrello.
 * Invariante OCL: farmaco != null && quantita > 0.
 */
public class VoceCarrello {
    private int id;
    private Farmaco farmaco;
    private int quantita;

    public VoceCarrello(int id, Farmaco farmaco, int quantita) {
        if (farmaco == null) {
            throw new IllegalArgumentException("Il farmaco non può essere null.");
        }
        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità deve essere strettamente positiva.");
        }
        this.id = id;
        this.farmaco = farmaco;
        this.quantita = quantita;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Farmaco getFarmaco() {
        return farmaco;
    }

    public int getQuantita() {
        return quantita;
    }

    public void setQuantita(int quantita) {
        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità deve essere strettamente positiva.");
        }
        this.quantita = quantita;
    }

    /**
     * Calcola il subtotale della riga usando il prezzo unitario attuale del farmaco.
     *
     * @return farmaco.prezzoUnitario * quantita
     */
    public BigDecimal calcolaSubtotale() {
        return farmaco.getPrezzoUnitario().multiply(BigDecimal.valueOf(quantita));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VoceCarrello)) return false;
        VoceCarrello that = (VoceCarrello) o;
        return Objects.equals(farmaco, that.farmaco);
    }

    @Override
    public int hashCode() {
        return Objects.hash(farmaco);
    }

    @Override
    public String toString() {
        return "VoceCarrello{" +
                "id=" + id +
                ", farmaco=" + farmaco.getNome() +
                ", quantita=" + quantita +
                '}';
    }
}