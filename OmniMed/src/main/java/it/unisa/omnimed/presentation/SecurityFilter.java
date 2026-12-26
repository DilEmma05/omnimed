package it.unisa.omnimed.presentation;

import java.io.IOException;
import java.util.Collection;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.SessionCookieConfig;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = { "/cart/*", "/orders/*", "/pharmacist/*", "/admin/*" })
public class SecurityFilter implements Filter {

    public static final String SESSION_USER_ID = "userId";
    public static final String SESSION_USER_ROLE = "userRole";

    public static final String ROLE_PAZIENTE = "PAZIENTE";
    public static final String ROLE_FARMACISTA = "FARMACISTA";
    public static final String ROLE_ADMIN = "ADMIN";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        ServletContext context = filterConfig.getServletContext();
        SessionCookieConfig cookieConfig = context.getSessionCookieConfig();
        if (cookieConfig != null) {
            cookieConfig.setHttpOnly(true);
            cookieConfig.setSecure(true);
            cookieConfig.setAttribute("SameSite", "Strict");
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        if (session == null
                || session.getAttribute(SESSION_USER_ID) == null
                || session.getAttribute(SESSION_USER_ROLE) == null) {
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Accesso negato: autenticazione richiesta.");
            return;
        }

        int sessionUserId = (Integer) session.getAttribute(SESSION_USER_ID);
        String role = String.valueOf(session.getAttribute(SESSION_USER_ROLE)).toUpperCase();

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());

        if (!isRoleAuthorized(path, role)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Accesso negato: ruolo non autorizzato per questa risorsa.");
            return;
        }

        if (ROLE_PAZIENTE.equals(role)) {
            String paramIdPaziente = req.getParameter("idPaziente");
            if (paramIdPaziente != null && !paramIdPaziente.isBlank()) {
                try {
                    int requestedId = Integer.parseInt(paramIdPaziente.trim());
                    if (requestedId != sessionUserId) {
                        res.sendError(HttpServletResponse.SC_FORBIDDEN,
                                "Violazione IDOR: impossibile accedere ai dati di un altro paziente.");
                        return;
                    }
                } catch (NumberFormatException e) {
                    res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parametro idPaziente non valido.");
                    return;
                }
            }
        }

        enforceCookieAttributes(res);

        chain.doFilter(request, response);
    }

    private boolean isRoleAuthorized(String path, String role) {
        if (path.startsWith("/cart") || path.startsWith("/orders")) {
            return ROLE_PAZIENTE.equals(role);
        }
        if (path.startsWith("/pharmacist")) {
            return ROLE_FARMACISTA.equals(role) || ROLE_ADMIN.equals(role);
        }
        if (path.startsWith("/admin")) {
            return ROLE_ADMIN.equals(role);
        }
        return false;
    }

    private void enforceCookieAttributes(HttpServletResponse res) {
        Collection<String> headers = res.getHeaders("Set-Cookie");
        if (headers == null || headers.isEmpty()) {
            return;
        }
        boolean first = true;
        for (String header : headers) {
            String updated = header;
            if (!updated.toLowerCase().contains("httponly")) {
                updated += "; HttpOnly";
            }
            if (!updated.toLowerCase().contains("secure")) {
                updated += "; Secure";
            }
            if (!updated.toLowerCase().contains("samesite")) {
                updated += "; SameSite=Strict";
            }
            if (first) {
                res.setHeader("Set-Cookie", updated);
                first = false;
            } else {
                res.addHeader("Set-Cookie", updated);
            }
        }
    }
}
