<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="it.unisa.omnimed.cartorder.entity.Ordine" %>
<%@ page import="it.unisa.omnimed.cartorder.entity.StatoOrdine" %>
<%@ page import="it.unisa.omnimed.cartorder.entity.VoceOrdine" %>
<%!
    private String esc(Object val) {
        if (val == null) return "";
        return val.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }
%>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    List<Ordine> ordini = (List<Ordine>) request.getAttribute("ordiniDaGestire");
    String errore = (String) request.getAttribute("errore");
%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>OmniMed - Gestione Ordini Farmacista</title>
    <link rel="stylesheet" href="<%= ctx %>/css/pharmacist-orders.css">
</head>
<body>
<div class="container">
    <h1>Dashboard Farmacista &mdash; Ordini da Gestire</h1>

    <% if (errore != null && !errore.isBlank()) { %>
        <div class="alert-error"><%= esc(errore) %></div>
    <% } %>

    <% if (ordini == null || ordini.isEmpty()) { %>
        <p>Nessun ordine in coda da gestire al momento.</p>
    <% } else { %>
        <% for (Ordine o : ordini) {
            StatoOrdine stato = o.getStato();
        %>
        <div class="order-card">
            <div class="order-header">
                <div>
                    <strong>Ordine #<%= o.getId() %></strong> &mdash; Paziente ID: <%= o.getIdPaziente() %>
                    <% if (o.getDataCreazione() != null) { %>
                        (<small><%= esc(o.getDataCreazione()) %></small>)
                    <% } %>
                </div>
                <span class="status-badge"><%= esc(stato.getDbValue()) %></span>
            </div>

            <ul class="order-items">
                <% for (VoceOrdine vo : o.getVociOrdine()) { %>
                    <li><%= esc(vo.getFarmaco().getNome()) %> &times; <%= vo.getQuantita() %></li>
                <% } %>
            </ul>

            <% if (o.getRicetta() != null) { %>
                <div class="ricetta-box">
                    <strong>Prescrizione NRE da convalidare:</strong><br>
                    Codice NRE: <code><%= esc(o.getRicetta().getCodiceNRE()) %></code> |
                    CF Paziente: <code><%= esc(o.getRicetta().getCodFisPaziente()) %></code> |
                    Scadenza: <strong><%= esc(o.getRicetta().getScadenza()) %></strong>
                </div>
            <% } %>

            <div class="pharmacist-actions">
                <% if (stato == StatoOrdine.IN_ATTESA_DI_VALIDAZIONE) { %>
                    <form action="<%= ctx %>/pharmacist/validate" method="post">
                        <input type="hidden" name="idOrdine" value="<%= o.getId() %>">
                        <input type="hidden" name="esito" value="true">
                        <button type="submit" class="btn btn-approve">Approva Ricetta (SSN)</button>
                    </form>
                    <form action="<%= ctx %>/pharmacist/validate" method="post">
                        <input type="hidden" name="idOrdine" value="<%= o.getId() %>">
                        <input type="hidden" name="esito" value="false">
                        <button type="submit" class="btn btn-reject">Respingi Ricetta</button>
                    </form>
                <% } else if (stato == StatoOrdine.APPROVATO) { %>
                    <form action="<%= ctx %>/pharmacist/status" method="post">
                        <input type="hidden" name="idOrdine" value="<%= o.getId() %>">
                        <input type="hidden" name="stato" value="PRONTO_PER_IL_RITIRO">
                        <button type="submit" class="btn btn-step">Segna Pronto per il Ritiro</button>
                    </form>
                <% } else if (stato == StatoOrdine.PRONTO_PER_IL_RITIRO) { %>
                    <form action="<%= ctx %>/pharmacist/status" method="post">
                        <input type="hidden" name="idOrdine" value="<%= o.getId() %>">
                        <input type="hidden" name="stato" value="CONSEGNATO">
                        <button type="submit" class="btn btn-approve">Conferma Consegna al Paziente</button>
                    </form>
                <% } %>
            </div>
        </div>
        <% } %>
    <% } %>
</div>
</body>
</html>
