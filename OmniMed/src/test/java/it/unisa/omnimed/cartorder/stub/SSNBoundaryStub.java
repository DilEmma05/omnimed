package it.unisa.omnimed.cartorder.stub;

import it.unisa.omnimed.cartorder.exception.ServizioSSNNonDisponibileException;
import it.unisa.omnimed.cartorder.integration.IPrescriptionValidation;
import it.unisa.omnimed.prescription.entity.Ricetta;

public class SSNBoundaryStub implements IPrescriptionValidation {

    public enum EsitoSimulato {
        VALIDA,
        NON_VALIDA,
        TIMEOUT_503
    }

    private EsitoSimulato esitoSimulato = EsitoSimulato.VALIDA;

    public void setEsitoSimulato(EsitoSimulato esitoSimulato) {
        this.esitoSimulato = esitoSimulato;
    }

    @Override
    public boolean validaRicetta(Ricetta ricetta) throws ServizioSSNNonDisponibileException {
        if (esitoSimulato == EsitoSimulato.TIMEOUT_503) {
            throw new ServizioSSNNonDisponibileException(
                    "HTTP 503 Service Unavailable: timeout connessione verso SSN_ExternalServer");
        }
        return esitoSimulato == EsitoSimulato.VALIDA;
    }
}
