package it.unisa.omnimed.cartorder.entity;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe stub condivisa per l'entità Ricetta medica (PrescriptionValidationSubsystem).
 */
public class Ricetta {
    private String codiceNRE;
    private LocalDate dataEmissione;
    private LocalDate dataScadenza;
    private String stato;
    private String codFisPaziente;
    private Integer idOrdine;
    
    public Ricetta() {
    }

    public Ricetta(String codiceNRE, LocalDate dataEmissione, LocalDate dataScadenza,
                   String stato, String codFisPaziente, Integer idOrdine) {
        this.codiceNRE = codiceNRE;
        this.dataEmissione = dataEmissione;
        this.dataScadenza = dataScadenza;
        this.stato = stato;
        this.codFisPaziente = codFisPaziente;
        this.idOrdine = idOrdine;
    }

    public String getCodiceNRE() {
        return codiceNRE;
    }

    public void setCodiceNRE(String codiceNRE) {
        this.codiceNRE = codiceNRE;
    }

    public LocalDate getDataEmissione() {
        return dataEmissione;
    }

    public void setDataEmissione(LocalDate dataEmissione) {
        this.dataEmissione = dataEmissione;
    }

    public LocalDate getDataScadenza() {
        return dataScadenza;
    }

    public void setDataScadenza(LocalDate dataScadenza) {
        this.dataScadenza = dataScadenza;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    public String getCodFisPaziente() {
        return codFisPaziente;
    }

    public void setCodFisPaziente(String codFisPaziente) {
        this.codFisPaziente = codFisPaziente;
    }

    public Integer getIdOrdine() {
        return idOrdine;
    }

    public void setIdOrdine(Integer idOrdine) {
        this.idOrdine = idOrdine;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ricetta)) return false;
        Ricetta ricetta = (Ricetta) o;
        return Objects.equals(codiceNRE, ricetta.codiceNRE);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codiceNRE);
    }

    @Override
    public String toString() {
        return "Ricetta{" +
                "codiceNRE='" + codiceNRE + '\'' +
                ", dataEmissione=" + dataEmissione +
                ", dataScadenza=" + dataScadenza +
                ", stato='" + stato + '\'' +
                ", codFisPaziente='" + codFisPaziente + '\'' +
                ", idOrdine=" + idOrdine +
                '}';
    }
}