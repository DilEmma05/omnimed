package it.unisa.omnimed.cartorder.entity;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Classe stub condivisa per l'entità Farmaco (CatalogManagementSubsystem).
 */
public class Farmaco {
    private int id;
    private String nome;
    private String tipologia; // "Etico" oppure "OTC"
    private BigDecimal prezzoUnitario;
    private int quantitaDisponibile;

    public Farmaco() {
    }

    public Farmaco(int id, String nome, String tipologia, BigDecimal prezzoUnitario, int quantitaDisponibile) {
        this.id = id;
        this.nome = nome;
        this.tipologia = tipologia;
        this.prezzoUnitario = prezzoUnitario;
        this.quantitaDisponibile = quantitaDisponibile;
    }

    /**
     * Verifica se la giacenza attuale copre la quantità richiesta.
     */
    public boolean haDisponibilita(int quantita) {
        return quantita > 0 && this.quantitaDisponibile >= quantita;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTipologia() {
        return tipologia;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }

    public BigDecimal getPrezzoUnitario() {
        return prezzoUnitario;
    }

    public void setPrezzoUnitario(BigDecimal prezzoUnitario) {
        this.prezzoUnitario = prezzoUnitario;
    }

    public int getQuantitaDisponibile() {
        return quantitaDisponibile;
    }

    public void setQuantitaDisponibile(int quantitaDisponibile) {
        this.quantitaDisponibile = quantitaDisponibile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Farmaco)) return false;
        Farmaco farmaco = (Farmaco) o;
        return id == farmaco.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Farmaco{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", tipologia='" + tipologia + '\'' +
                ", prezzoUnitario=" + prezzoUnitario +
                ", quantitaDisponibile=" + quantitaDisponibile +
                '}';
    }
}