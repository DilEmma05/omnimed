package it.unisa.omnimed.presentation;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import it.unisa.omnimed.cartorder.entity.Carrello;
import it.unisa.omnimed.cartorder.entity.Ordine;
import it.unisa.omnimed.cartorder.exception.CarrelloVuotoException;
import it.unisa.omnimed.cartorder.exception.OrdineNonTrovatoException;
import it.unisa.omnimed.cartorder.exception.PagamentoRifiutatoException;
import it.unisa.omnimed.cartorder.exception.QuantitaNonDisponibileException;
import it.unisa.omnimed.cartorder.exception.StatoOrdineNonValidoException;
import it.unisa.omnimed.cartorder.service.ICartOrderService;
import it.unisa.omnimed.prescription.entity.Ricetta;

@WebServlet("/orders/*")
public class OrderServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        int idPaziente = getSessionUserId(req);
        ICartOrderService service = CartOrderServiceFactory.getService();
        String pathInfo = req.getPathInfo();

        if ("/checkout".equalsIgnoreCase(pathInfo)) {
            Carrello carrello = service.visualizzaCarrello(idPaziente);
            req.setAttribute("carrello", carrello);
            req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, res);
            return;
        }

        List<Ordine> ordini = service.consultaStoricoOrdini(idPaziente);
        req.setAttribute("ordini", ordini);
        req.getRequestDispatcher("/WEB-INF/views/orders.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        int idPaziente = getSessionUserId(req);
        ICartOrderService service = CartOrderServiceFactory.getService();
        String action = resolveAction(req);

        if ("create".equals(action)) {
            handleCreaOrdine(req, res, idPaziente, service);
        } else if ("cancel".equals(action)) {
            handleAnnullaOrdine(req, res, idPaziente, service);
        } else {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Azione ordine non valida.");
        }
    }

    private void handleCreaOrdine(HttpServletRequest req, HttpServletResponse res,
                                  int idPaziente, ICartOrderService service)
            throws ServletException, IOException {
        try {
            Ricetta ricetta = parseRicettaFromRequest(req);
            service.creaOrdine(idPaziente, ricetta);
            res.sendRedirect(req.getContextPath() + "/orders");

        } catch (CarrelloVuotoException | QuantitaNonDisponibileException
                 | PagamentoRifiutatoException | IllegalArgumentException | DateTimeParseException e) {
            req.setAttribute("errore", e.getMessage());
            req.setAttribute("carrello", service.visualizzaCarrello(idPaziente));
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, res);
        }
    }

    private void handleAnnullaOrdine(HttpServletRequest req, HttpServletResponse res,
                                     int idPaziente, ICartOrderService service)
            throws ServletException, IOException {
        try {
            int idOrdine = Integer.parseInt(req.getParameter("idOrdine"));
            service.annullaOrdine(idOrdine);
            res.sendRedirect(req.getContextPath() + "/orders");

        } catch (OrdineNonTrovatoException | StatoOrdineNonValidoException | PagamentoRifiutatoException e) {
            req.setAttribute("errore", e.getMessage());
            req.setAttribute("ordini", service.consultaStoricoOrdini(idPaziente));
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.getRequestDispatcher("/WEB-INF/views/orders.jsp").forward(req, res);
        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID ordine non valido.");
        }
    }

    private Ricetta parseRicettaFromRequest(HttpServletRequest req) {
        String codiceNRE = req.getParameter("codiceNRE");
        if (codiceNRE == null || codiceNRE.isBlank()) {
            return null;
        }
        String codFisPaziente = req.getParameter("codFisPaziente");
        String scadenzaStr = req.getParameter("scadenza");
        if (codFisPaziente == null || codFisPaziente.isBlank()
                || scadenzaStr == null || scadenzaStr.isBlank()) {
            throw new IllegalArgumentException(
                    "Inserire codice NRE, codice fiscale e data di scadenza della ricetta.");
        }
        LocalDate scadenza = LocalDate.parse(scadenzaStr.trim());
        return new Ricetta(codiceNRE.trim(), codFisPaziente.trim().toUpperCase(), scadenza);
    }

    private int getSessionUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (Integer) session.getAttribute(SecurityFilter.SESSION_USER_ID);
    }

    private String resolveAction(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo != null && pathInfo.length() > 1) {
            return pathInfo.substring(1).toLowerCase();
        }
        String param = req.getParameter("action");
        return param != null ? param.trim().toLowerCase() : "";
    }
}
