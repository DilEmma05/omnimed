package it.unisa.omnimed.cartorder.integration;

import it.unisa.omnimed.cartorder.exception.ServizioSSNNonDisponibileException;
import it.unisa.omnimed.prescription.entity.Ricetta;

public interface IPrescriptionValidation {

    boolean validaRicetta(Ricetta ricetta) throws ServizioSSNNonDisponibileException;
}
