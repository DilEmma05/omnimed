package it.unisa.omnimed.presentation;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import it.unisa.omnimed.cartorder.entity.Carrello;
import it.unisa.omnimed.cartorder.exception.QuantitaNonDisponibileException;
import it.unisa.omnimed.cartorder.service.ICartOrderService;

@WebServlet("/cart/*")
public class CartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        int idPaziente = getSessionUserId(req);
        ICartOrderService service = CartOrderServiceFactory.getService();

        Carrello carrello = service.visualizzaCarrello(idPaziente);
        req.setAttribute("carrello", carrello);
        req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        int idPaziente = getSessionUserId(req);
        ICartOrderService service = CartOrderServiceFactory.getService();
        String action = resolveAction(req);

        try {
            switch (action) {
                case "add": {
                    int idFarmaco = Integer.parseInt(req.getParameter("idFarmaco"));
                    int quantita = Integer.parseInt(req.getParameter("quantita"));
                    service.aggiungiAlCarrello(idPaziente, idFarmaco, quantita);
                    break;
                }
                case "update": {
                    int idFarmaco = Integer.parseInt(req.getParameter("idFarmaco"));
                    int quantita = Integer.parseInt(req.getParameter("quantita"));
                    service.aggiornaQuantita(idPaziente, idFarmaco, quantita);
                    break;
                }
                case "remove": {
                    int idFarmaco = Integer.parseInt(req.getParameter("idFarmaco"));
                    service.rimuoviDalCarrello(idPaziente, idFarmaco);
                    break;
                }
                case "clear": {
                    service.svuotaCarrello(idPaziente);
                    break;
                }
                default:
                    res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Azione carrello non valida.");
                    return;
            }
            res.sendRedirect(req.getContextPath() + "/cart");

        } catch (QuantitaNonDisponibileException e) {
            req.setAttribute("errore", e.getMessage());
            req.setAttribute("carrello", service.visualizzaCarrello(idPaziente));
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, res);
        } catch (NumberFormatException e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parametri numerici non validi.");
        }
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
