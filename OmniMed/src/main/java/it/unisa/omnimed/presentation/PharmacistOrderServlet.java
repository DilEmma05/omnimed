package it.unisa.omnimed.presentation;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import it.unisa.omnimed.cartorder.entity.Ordine;
import it.unisa.omnimed.cartorder.exception.OrdineNonTrovatoException;
import it.unisa.omnimed.cartorder.exception.ServizioSSNNonDisponibileException;
import it.unisa.omnimed.cartorder.exception.StatoOrdineNonValidoException;
import it.unisa.omnimed.cartorder.service.ICartOrderService;

@WebServlet("/pharmacist/*")
public class PharmacistOrderServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        ICartOrderService service = CartOrderServiceFactory.getService();
        List<Ordine> ordiniDaGestire = service.recuperaOrdiniDaGestire();
        req.setAttribute("ordiniDaGestire", ordiniDaGestire);
        req.getRequestDispatcher("/WEB-INF/views/pharmacist-orders.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        ICartOrderService service = CartOrderServiceFactory.getService();
        String action = resolveAction(req);

        try {
            int idOrdine = Integer.parseInt(req.getParameter("idOrdine"));

            if ("validate".equals(action)) {
                HttpSession session = req.getSession(false);
                int idFarmacista = (Integer) session.getAttribute(SecurityFilter.SESSION_USER_ID);
                boolean esito = Boolean.parseBoolean(req.getParameter("esito"));
                service.convalidaRicetta(idOrdine, idFarmacista, esito);
            } else if ("status".equals(action)) {
                String nuovoStato = req.getParameter("stato");
                service.aggiornaStatoOrdine(idOrdine, nuovoStato);
            } else {
                res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Azione farmacista non valida.");
                return;
            }
            res.sendRedirect(req.getContextPath() + "/pharmacist/orders");

        } catch (ServizioSSNNonDisponibileException e) {
            req.setAttribute("errore", "Servizio SSN momentaneamente non disponibile: " + e.getMessage());
            req.setAttribute("ordiniDaGestire", service.recuperaOrdiniDaGestire());
            res.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            req.getRequestDispatcher("/WEB-INF/views/pharmacist-orders.jsp").forward(req, res);

        } catch (OrdineNonTrovatoException | StatoOrdineNonValidoException e) {
            req.setAttribute("errore", e.getMessage());
            req.setAttribute("ordiniDaGestire", service.recuperaOrdiniDaGestire());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.getRequestDispatcher("/WEB-INF/views/pharmacist-orders.jsp").forward(req, res);

        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID ordine non valido.");
        }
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
