package it.unisa.omnimed.cartorder.integration;

import java.math.BigDecimal;
import it.unisa.omnimed.cartorder.exception.PagamentoRifiutatoException;

public interface IPaymentGateway {

    String addebita(int idPaziente, BigDecimal importo) throws PagamentoRifiutatoException;

    boolean rimborsa(int idOrdine, BigDecimal importo) throws PagamentoRifiutatoException;
}
