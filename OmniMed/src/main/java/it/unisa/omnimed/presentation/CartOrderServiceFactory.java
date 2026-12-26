package it.unisa.omnimed.presentation;

import java.time.LocalDate;
import it.unisa.omnimed.cartorder.control.Carrello_Control;
import it.unisa.omnimed.cartorder.control.Ordine_Control;
import it.unisa.omnimed.cartorder.integration.INotificationService;
import it.unisa.omnimed.cartorder.integration.IPaymentGateway;
import it.unisa.omnimed.cartorder.integration.IPrescriptionValidation;
import it.unisa.omnimed.cartorder.integration.PaymentGatewayAdapter;
import it.unisa.omnimed.cartorder.integration.SmtpNotificationAdapter;
import it.unisa.omnimed.cartorder.service.CartOrderFacade;
import it.unisa.omnimed.cartorder.service.ICartOrderService;
import it.unisa.omnimed.persistence.DataPersistence;
import it.unisa.omnimed.persistence.IDataPersistence;

public final class CartOrderServiceFactory {

    private static volatile ICartOrderService instance;

    private CartOrderServiceFactory() {
    }

    public static ICartOrderService getService() {
        if (instance == null) {
            synchronized (CartOrderServiceFactory.class) {
                if (instance == null) {
                    IDataPersistence persistence = new DataPersistence();
                    IPaymentGateway paymentGateway = new PaymentGatewayAdapter();
                    INotificationService notificationService = new SmtpNotificationAdapter();
                    IPrescriptionValidation prescriptionValidation = ricetta ->
                            ricetta != null
                            && ricetta.getCodiceNRE() != null
                            && ricetta.getCodiceNRE().trim().length() == 15
                            && ricetta.getScadenza() != null
                            && !ricetta.getScadenza().isBefore(LocalDate.now());

                    Carrello_Control carrelloControl = new Carrello_Control(persistence);
                    Ordine_Control ordineControl = new Ordine_Control(
                            persistence,
                            paymentGateway,
                            prescriptionValidation,
                            notificationService
                    );
                    instance = new CartOrderFacade(carrelloControl, ordineControl);
                }
            }
        }
        return instance;
    }
}
