package it.unisa.omnimed.cartorder.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import it.unisa.omnimed.cartorder.exception.StatoOrdineNonValidoException;

/**
 * Rappresenta un ordine effettuato da un paziente, congelando i prezzi tramite VoceOrdine
 * e gestendo il ciclo di vita tramite la macchina a stati StatoOrdine.
 */
public class Ordine {
    private int id;
    private int idPaziente;
    private Integer idFarmacista; // Nullable fino alla convalida o preparazione
    private LocalDateTime dataCreazione;
    private LocalDateTime dataRitiro; // Nullable fino alla consegna
    private StatoOrdine stato;
    private BigDecimal totale;
    private List<VoceOrdine> vociOrdine;
    private Ricetta ricetta; // 0..1 (obbligatoria se IN_ATTESA_DI_VALIDAZIONE)

    public Ordine(int idPaziente, List<VoceOrdine> vociOrdine, Ricetta ricetta, StatoOrdine statoIniziale) {
        if (idPaziente <= 0) {
            throw new IllegalArgumentException("idPaziente deve essere positivo.");
        }
        if (vociOrdine == null || vociOrdine.isEmpty()) {
            throw new IllegalArgumentException("Un ordine deve contenere almeno una voce.");
        }
        if (statoIniziale == null) {
            throw new IllegalArgumentException("Lo stato iniziale non può essere null.");
        }
        if (statoIniziale == StatoOrdine.IN_ATTESA_DI_VALIDAZIONE && ricetta == null) {
            throw new IllegalArgumentException("La ricetta è obbligatoria per ordini in attesa di validazione.");
        }
        this.idPaziente = idPaziente;
        this.vociOrdine = new ArrayList<>(vociOrdine);
        this.ricetta = ricetta;
        this.stato = statoIniziale;
        this.dataCreazione = LocalDateTime.now();
        this.totale = calcolaTotale();
    }

    /**
     * Calcola il totale complessivo dell'ordine sommando i subtotali delle voci.
     *
     * @return importo totale in BigDecimal
     */
    public BigDecimal calcolaTotale() {
        BigDecimal somma = BigDecimal.ZERO;
        for (VoceOrdine voce : vociOrdine) {
            somma = somma.add(voce.calcolaSubtotale());
        }
        return somma;
    }

    /**
     * Esegue la transizione verso un nuovo stato verificando le regole di StatoOrdine.
     * Se il nuovo stato è CONSEGNATO e dataRitiro non è impostata, la imposta al momento attuale.
     *
     * @param nuovoStato stato di destinazione
     * @throws StatoOrdineNonValidoException se nuovoStato è null o la transizione non è ammessa
     */
    public void transizionaStato(StatoOrdine nuovoStato) throws StatoOrdineNonValidoException {
        if (nuovoStato == null || !this.stato.puoTransizionareA(nuovoStato)) {
            throw new StatoOrdineNonValidoException(
                    "Transizione non ammessa da " + this.stato + " a " + nuovoStato);
        }
        this.stato = nuovoStato;
        if (nuovoStato == StatoOrdine.CONSEGNATO && this.dataRitiro == null) {
            this.dataRitiro = LocalDateTime.now();
        }
    }

    /**
     * Indica se l'ordine richiede validazione della ricetta da parte del farmacista.
     *
     * @return true se lo stato è IN_ATTESA_DI_VALIDAZIONE
     */
    public boolean richiedeValidazioneRicetta() {
        return this.stato == StatoOrdine.IN_ATTESA_DI_VALIDAZIONE;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPaziente() {
        return idPaziente;
    }

    public Integer getIdFarmacista() {
        return idFarmacista;
    }

    public void setIdFarmacista(Integer idFarmacista) {
        this.idFarmacista = idFarmacista;
    }

    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }

    public void setDataCreazione(LocalDateTime dataCreazione) {
        this.dataCreazione = dataCreazione;
    }

    public LocalDateTime getDataRitiro() {
        return dataRitiro;
    }

    public void setDataRitiro(LocalDateTime dataRitiro) {
        this.dataRitiro = dataRitiro;
    }

    public StatoOrdine getStato() {
        return stato;
    }

    public BigDecimal getTotale() {
        return totale;
    }

    public List<VoceOrdine> getVociOrdine() {
        return Collections.unmodifiableList(vociOrdine);
    }

    public Ricetta getRicetta() {
        return ricetta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ordine)) return false;
        Ordine ordine = (Ordine) o;
        return id == ordine.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Ordine{" +
                "id=" + id +
                ", idPaziente=" + idPaziente +
                ", stato=" + stato +
                ", totale=" + totale +
                ", dataCreazione=" + dataCreazione +
                '}';
    }
}