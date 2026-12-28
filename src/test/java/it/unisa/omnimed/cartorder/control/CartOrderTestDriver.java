package it.unisa.omnimed.cartorder.control;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import it.unisa.omnimed.cartorder.entity.*;
import it.unisa.omnimed.cartorder.exception.*;
import it.unisa.omnimed.cartorder.integration.*;
import it.unisa.omnimed.persistence.*;

class CartOrderTestDriver {

    @Mock private IDataPersistence dataPersistence;
    @Mock private CarrelloDAO carrelloDAO;
    @Mock private FarmacoDAO farmacoDAO;
    @Mock private OrdineDAO ordineDAO;
    @Mock private RicettaDAO ricettaDAO;

    @Mock private IPaymentGateway paymentGatewayStub;
    @Mock private INotificationService notificationStub;
    @Mock private IPrescriptionValidation ssnBoundaryStub;

    private Carrello_Control carrelloControl;
    private Ordine_Control ordineControl;
    private RegistroOrdini registroOrdini;

    private Farmaco farmaco10; // OTC, 8.50, giacenza 12
    private Farmaco farmaco11; // OTC, 15.00, giacenza 5
    private Farmaco farmaco20; // Etico, 22.00, giacenza 10

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(dataPersistence.getCarrelloDAO()).thenReturn(carrelloDAO);
        when(dataPersistence.getFarmacoDAO()).thenReturn(farmacoDAO);
        when(dataPersistence.getRicettaDAO()).thenReturn(ricettaDAO);

        registroOrdini = new RegistroOrdini(ordineDAO);
        carrelloControl = new Carrello_Control(dataPersistence);
        ordineControl = new Ordine_Control(
                dataPersistence, registroOrdini, paymentGatewayStub,
                notificationStub, ssnBoundaryStub);

        farmaco10 = new Farmaco(10, "Farmaco OTC 10", "Da banco", new BigDecimal("8.50"), 12);
        farmaco11 = new Farmaco(11, "Farmaco OTC 11", "Da banco", new BigDecimal("15.00"), 5);
        farmaco20 = new Farmaco(20, "Farmaco Etico 20", "Etico", new BigDecimal("22.00"), 10);

        when(farmacoDAO.findById(10)).thenReturn(farmaco10);
        when(farmacoDAO.findById(11)).thenReturn(farmaco11);
        when(farmacoDAO.findById(20)).thenReturn(farmaco20);
    }

    // ==================== TC_CART ====================

    @Test
    void TC_CART_01_AggiungiAlCarrelloValoriLimite() throws Exception {
        Carrello carrello = new Carrello(1, 101);
        when(carrelloDAO.findByPaziente(101)).thenReturn(carrello);

        carrelloControl.aggiungiAlCarrello(101, 10, 1); // limite inferiore
        carrelloControl.aggiungiAlCarrello(101, 11, 5); // limite superiore = giacenza

        Carrello risultato = carrelloControl.visualizzaCarrello(101);
        assertEquals(2, risultato.getVoci().size());
        assertEquals(1, risultato.getQuantitaPerFarmaco(10));
        assertEquals(5, risultato.getQuantitaPerFarmaco(11));
        assertEquals(0, new BigDecimal("83.50").compareTo(risultato.calcolaTotale()));
    }

    @Test
    void TC_CART_02_AggiungiQuantitaFuoriIntervallo() {
        Carrello carrello = new Carrello(1, 101);
        when(carrelloDAO.findByPaziente(101)).thenReturn(carrello);

        assertThrows(QuantitaNonDisponibileException.class,
                () -> carrelloControl.aggiungiAlCarrello(101, 10, 0));  // 2a
        assertThrows(QuantitaNonDisponibileException.class,
                () -> carrelloControl.aggiungiAlCarrello(101, 10, -1)); // 2b
        assertThrows(QuantitaNonDisponibileException.class,
                () -> carrelloControl.aggiungiAlCarrello(101, 10, 13)); // 2c

        assertTrue(carrello.getVoci().isEmpty());
    }

    @Test
    void TC_CART_03_IncrementoOltreGiacenza() {
        Carrello carrello = new Carrello(1, 101);
        carrello.aggiungiVoce(farmaco11, 4);
        when(carrelloDAO.findByPaziente(101)).thenReturn(carrello);

        assertThrows(QuantitaNonDisponibileException.class,
                () -> carrelloControl.aggiungiAlCarrello(101, 11, 2)); // 4 + 2 = 6 > 5

        assertEquals(4, carrello.getQuantitaPerFarmaco(11));
    }

    @Test
    void TC_CART_04_ModificaRimuoviSvuota() throws Exception {
        Carrello carrello = new Carrello(1, 101);
        carrello.aggiungiVoce(farmaco10, 1);
        carrello.aggiungiVoce(farmaco11, 2);
        when(carrelloDAO.findByPaziente(101)).thenReturn(carrello);

        // Passo 1
        carrelloControl.aggiornaQuantita(101, 10, 3);
        assertEquals(3, carrelloControl.visualizzaCarrello(101).getQuantitaPerFarmaco(10));
        assertEquals(0, new BigDecimal("55.50").compareTo(carrello.calcolaTotale()));

        // Passo 2
        carrelloControl.rimuoviDalCarrello(101, 11);
        assertEquals(1, carrello.getVoci().size());
        assertEquals(0, new BigDecimal("25.50").compareTo(carrello.calcolaTotale()));

        // Passo 3
        carrelloControl.svuotaCarrello(101);
        assertTrue(carrelloControl.visualizzaCarrello(101).getVoci().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(carrello.calcolaTotale()));
    }

    // ==================== TC_ORD ====================

    @Test
    void TC_ORD_01_CreaOrdineSoloOTC() throws Exception {
        Carrello carrello = new Carrello(1, 101);
        carrello.aggiungiVoce(farmaco10, 1);
        carrello.aggiungiVoce(farmaco11, 1);
        when(carrelloDAO.findByPaziente(101)).thenReturn(carrello);
        when(ordineDAO.salvaOrdine(any(Ordine.class))).thenAnswer(inv -> inv.getArgument(0));

        Ordine ordine = ordineControl.creaOrdine(101, null);

        assertEquals(StatoOrdine.APPROVATO, ordine.getStato());
        assertNull(ordine.getRicetta());
        assertEquals(2, ordine.getVociOrdine().size());
        assertEquals(0, new BigDecimal("23.50").compareTo(ordine.getTotale()));
        assertEquals(11, farmaco10.getQuantitaDisponibile());
        assertEquals(4, farmaco11.getQuantitaDisponibile());
        assertTrue(carrello.getVoci().isEmpty());
        verify(notificationStub, times(1)).inviaConfermaOrdine(eq(101), any(Ordine.class));
    }

    @Test
    void TC_ORD_02_CreaOrdineConFarmacoEticoERicetta() throws Exception {
        Carrello carrello = new Carrello(2, 102);
        carrello.aggiungiVoce(farmaco20, 1);
        Ricetta ricetta = new Ricetta("1200A9876543210", LocalDate.of(2026, 12, 17), LocalDate.of(2027, 1, 15), "In attesa", "BVEMME05A41H703X", null);

        when(carrelloDAO.findByPaziente(102)).thenReturn(carrello);
        when(ordineDAO.salvaOrdine(any(Ordine.class))).thenAnswer(inv -> inv.getArgument(0));

        Ordine ordine = ordineControl.creaOrdine(102, ricetta);

        assertEquals(StatoOrdine.IN_ATTESA_DI_VALIDAZIONE, ordine.getStato());
        assertEquals(0, new BigDecimal("22.00").compareTo(ordine.getTotale()));
        assertEquals(9, farmaco20.getQuantitaDisponibile());
        assertTrue(carrello.getVoci().isEmpty());
        verifyNoInteractions(ssnBoundaryStub);
    }

    @Test
    void TC_ORD_03_CarrelloVuotoOEticoSenzaRicetta() {
        // Sottocaso 3a: carrello vuoto
        when(carrelloDAO.findByPaziente(103)).thenReturn(new Carrello(3, 103));
        assertThrows(CarrelloVuotoException.class, () -> ordineControl.creaOrdine(103, null));

        // Sottocaso 3b: farmaco Etico senza ricetta -> IllegalArgumentException da specifica
        Carrello carrelloEtico = new Carrello(2, 102);
        carrelloEtico.aggiungiVoce(farmaco20, 1);
        when(carrelloDAO.findByPaziente(102)).thenReturn(carrelloEtico);

        assertThrows(IllegalArgumentException.class, () -> ordineControl.creaOrdine(102, null));
        verifyNoInteractions(paymentGatewayStub);
    }

    @Test
    void TC_ORD_04_RifiutoPagamento() throws Exception {
        Carrello carrello = new Carrello(1, 101);
        carrello.aggiungiVoce(farmaco10, 1);
        when(carrelloDAO.findByPaziente(101)).thenReturn(carrello);
        doThrow(new PagamentoRifiutatoException("Pagamento rifiutato"))
                .when(paymentGatewayStub).addebita(eq(101), any(BigDecimal.class));

        assertThrows(PagamentoRifiutatoException.class, () -> ordineControl.creaOrdine(101, null));

        assertEquals(12, farmaco10.getQuantitaDisponibile());
        assertFalse(carrello.getVoci().isEmpty());
    }

    // ==================== TC_FSM ====================

    @Test
    void TC_FSM_01_ConvalidaRicettaNegativa() throws Exception {
        farmaco20.decrementaQuantita(2); // scorta a 8
        Ricetta ricetta = new Ricetta("1200A9876543210", LocalDate.of(2026, 12, 17), LocalDate.of(2027, 1, 15), "In attesa", "BVEMME05A41H703X", 500);
        VoceOrdine voce = new VoceOrdine(0, farmaco20, 2, new BigDecimal("22.00"));
        Ordine ordine = new Ordine(102, List.of(voce), ricetta, StatoOrdine.IN_ATTESA_DI_VALIDAZIONE);
        ordine.setId(500);

        when(ordineDAO.findById(500)).thenReturn(ordine);
        when(ssnBoundaryStub.verificaRicettaNRE("1200A9876543210")).thenReturn(false);

        ordineControl.convalidaRicetta(500, 201, false);

        assertEquals(StatoOrdine.NON_APPROVATO, ordine.getStato());
        assertEquals(201, ordine.getIdFarmacista());
        assertEquals(10, farmaco20.getQuantitaDisponibile()); // ripristinata 8 -> 10
        verify(paymentGatewayStub, times(1)).rimborsa(eq(500), any(BigDecimal.class));
        verify(notificationStub, times(1)).inviaAggiornamentoStato(eq(102), eq(ordine));
    }

    @Test
    void TC_FSM_02_CicloDiVitaCompleto() throws Exception {
        Ricetta ricetta = new Ricetta("1200A9876543210", LocalDate.of(2026, 12, 17), LocalDate.of(2027, 1, 15), "In attesa", "BVEMME05A41H703X", 501);
        VoceOrdine voce = new VoceOrdine(0, farmaco20, 1, new BigDecimal("22.00"));
        Ordine ordine = new Ordine(102, List.of(voce), ricetta, StatoOrdine.IN_ATTESA_DI_VALIDAZIONE);
        ordine.setId(501);

        when(ordineDAO.findById(501)).thenReturn(ordine);
        when(ssnBoundaryStub.verificaRicettaNRE("1200A9876543210")).thenReturn(true);

        // Passo 1
        ordineControl.convalidaRicetta(501, 201, true);
        assertEquals(StatoOrdine.APPROVATO, ordine.getStato());
        verify(ssnBoundaryStub, times(1)).registrazioneErogazioneNRE("1200A9876543210", 501);

        // Passo 2
        ordineControl.aggiornaStatoOrdine(501, "Pronto per il ritiro");
        assertEquals(StatoOrdine.PRONTO_PER_IL_RITIRO, ordine.getStato());

        // Passo 3
        ordineControl.aggiornaStatoOrdine(501, "Consegnato");
        assertEquals(StatoOrdine.CONSEGNATO, ordine.getStato());
        assertNotNull(ordine.getDataRitiro());
        verify(notificationStub, times(3)).inviaAggiornamentoStato(eq(102), eq(ordine));
    }

    @Test
    void TC_FSM_03_TransizioniIllegaliOrdineInesistenteEAnnullamentoVietato() {
        VoceOrdine voce = new VoceOrdine(0, farmaco20, 1, new BigDecimal("22.00"));
        Ordine ordine502 = new Ordine(102, List.of(voce), null, StatoOrdine.IN_ATTESA_DI_VALIDAZIONE);
        ordine502.setId(502);
        Ordine ordine501 = new Ordine(102, List.of(voce), null, StatoOrdine.CONSEGNATO);
        ordine501.setId(501);

        when(ordineDAO.findById(502)).thenReturn(ordine502);
        when(ordineDAO.findById(501)).thenReturn(ordine501);
        when(ordineDAO.findById(99999)).thenReturn(null);

        // 3a: salto di stato illecito
        assertThrows(StatoOrdineNonValidoException.class,
                () -> ordineControl.aggiornaStatoOrdine(502, "Consegnato"));
        // 3b: stato non riconosciuto
        assertThrows(StatoOrdineNonValidoException.class,
                () -> ordineControl.aggiornaStatoOrdine(502, "STATO_INESISTENTE"));
        // 3c: annullamento su stato terminale
        assertThrows(StatoOrdineNonValidoException.class,
                () -> ordineControl.annullaOrdine(501));
        // 3d: ordine inesistente -> OrdineNonTrovatoException da specifica
        assertThrows(OrdineNonTrovatoException.class,
                () -> ordineControl.aggiornaStatoOrdine(99999, "Pronto per il ritiro"));

        verifyNoInteractions(paymentGatewayStub);
    }

    @Test
    void TC_FSM_04_IndisponibilitaSSN() throws Exception {
        Ricetta ricetta = new Ricetta("1200A9876543210", LocalDate.of(2026, 12, 17), LocalDate.of(2027, 1, 15), "In attesa", "BVEMME05A41H703X", 502);
        VoceOrdine voce = new VoceOrdine(0, farmaco20, 1, new BigDecimal("22.00"));
        Ordine ordine = new Ordine(102, List.of(voce), ricetta, StatoOrdine.IN_ATTESA_DI_VALIDAZIONE);
        ordine.setId(502);

        when(ordineDAO.findById(502)).thenReturn(ordine);
        when(ssnBoundaryStub.verificaRicettaNRE("1200A9876543210"))
                .thenThrow(new ServizioSSNNonDisponibileException("Timeout HTTP 503"));

        assertThrows(ServizioSSNNonDisponibileException.class,
                () -> ordineControl.convalidaRicetta(502, 201, true));

        assertEquals(StatoOrdine.IN_ATTESA_DI_VALIDAZIONE, ordine.getStato());
    }
}