package it.unisa.omnimed.cartorder.entity;

/**
 * Enumerazione degli stati ammessi per un Ordine e delle regole di transizione consentite.
 * Corrispondenza 1-a-1 con l'attributo stato della tabella ORDINE.
 */
public enum StatoOrdine {
    IN_ATTESA_DI_VALIDAZIONE("In attesa di validazione"),
    APPROVATO("Approvato"),
    NON_APPROVATO("Non approvato"),
    PRONTO_PER_IL_RITIRO("Pronto per il ritiro"),
    CONSEGNATO("Consegnato");

    private final String dbValue;

    StatoOrdine(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    /**
     * Verifica se la transizione dallo stato corrente allo stato di destinazione è ammessa.
     *
     * @param destinazione stato verso cui si desidera transizionare
     * @return true se la transizione è valida, false altrimenti
     */
    public boolean puoTransizionareA(StatoOrdine destinazione) {
        if (destinazione == null) {
            return false;
        }
        return switch (this) {
            case IN_ATTESA_DI_VALIDAZIONE ->
                    destinazione == APPROVATO || destinazione == NON_APPROVATO;
            case APPROVATO ->
                    destinazione == PRONTO_PER_IL_RITIRO;
            case PRONTO_PER_IL_RITIRO ->
                    destinazione == CONSEGNATO;
            case NON_APPROVATO, CONSEGNATO -> false; // Stati terminali
        };
    }

    /**
     * Converte il valore testuale proveniente dal database o dalla Facade nel relativo enum.
     *
     * @param valore stringa rappresentante lo stato
     * @return lo StatoOrdine corrispondente, oppure null se non riconosciuto
     */
    public static StatoOrdine fromDbValue(String valore) {
        if (valore == null) {
            return null;
        }
        for (StatoOrdine stato : values()) {
            if (stato.dbValue.equalsIgnoreCase(valore.trim()) || stato.name().equalsIgnoreCase(valore.trim())) {
                return stato;
            }
        }
        return null;
    }
}