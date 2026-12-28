package it.unisa.omnimed.cartorder.entity;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Rappresenta una singola riga di un Ordine, con snapshot del prezzo al momento del checkout.
 * Invariante OCL: farmaco != null && quantita > 0 && prezzoAcquisto > 0.
 */
public class VoceOrdine {
    private int id;
    private Farmaco farmaco;
    private int quantita;
    private BigDecimal prezzoAcquisto; // Snapshot di farmaco.prezzoUnitario al checkout

    public VoceOrdine(int id, Farmaco farmaco, int quantita, BigDecimal prezzoAcquisto) {
        if (farmaco == null) {
            throw new IllegalArgumentException("Il farmaco non può essere null.");
        }
        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità deve essere strettamente positiva.");
        }
        if (prezzoAcquisto == null || prezzoAcquisto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Il prezzo di acquisto deve essere maggiore di zero.");
        }
        this.id = id;
        this.farmaco = farmaco;
        this.quantita = quantita;
        this.prezzoAcquisto = prezzoAcquisto;
    }

    /**
     * Calcola il subtotale della riga utilizzando aritmetica esatta BigDecimal.
     *
     * @return prezzoAcquisto * quantita
     */
    public BigDecimal calcolaSubtotale() {
        return prezzoAcquisto.multiply(BigDecimal.valueOf(quantita));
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

    public BigDecimal getPrezzoAcquisto() {
        return prezzoAcquisto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VoceOrdine)) return false;
        VoceOrdine that = (VoceOrdine) o;
        return id == that.id && Objects.equals(farmaco, that.farmaco);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, farmaco);
    }

    @Override
    public String toString() {
        return "VoceOrdine{" +
                "id=" + id +
                ", farmaco=" + farmaco.getNome() +
                ", quantita=" + quantita +
                ", prezzoAcquisto=" + prezzoAcquisto +
                '}';
    }
}