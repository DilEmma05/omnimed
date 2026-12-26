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
    List<Ordine> ordini = (List<Ordine>) request.getAttribute("ordini");
    String errore = (String) request.getAttribute("errore");
%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>OmniMed - I miei Ordini</title>
    <link rel="stylesheet" href="<%= ctx %>/css/orders.css">
</head>
<body>
<div class="container">
    <nav class="main-nav">
        <a href="<%= ctx %>/cart">Carrello</a>
        <a href="<%= ctx %>/orders">I miei Ordini</a>
    </nav>

    <h1>Storico Ordini</h1>

    <% if (errore != null && !errore.isBlank()) { %>
        <div class="alert-error"><%= esc(errore) %></div>
    <% } %>

    <% if (ordini == null || ordini.isEmpty()) { %>
        <p>Non hai ancora effettuato alcun ordine.</p>
    <% } else { %>
        <% for (Ordine o : ordini) {
            StatoOrdine stato = o.getStato();
            boolean annullabile = (stato != StatoOrdine.CONSEGNATO && stato != StatoOrdine.NON_APPROVATO);
        %>
        <div class="order-card">
            <div class="order-header">
                <div>
                    <strong>Ordine #<%= o.getId() %></strong>
                    <% if (o.getDataCreazione() != null) { %>
                        &mdash; <small><%= esc(o.getDataCreazione()) %></small>
                    <% } %>
                </div>
                <span class="status-badge"><%= esc(stato.getDbValue()) %></span>
            </div>

            <ul class="order-items">
                <% for (VoceOrdine vo : o.getVociOrdine()) { %>
                    <li>
                        <%= esc(vo.getFarmaco().getNome()) %> &times; <%= vo.getQuantita() %>
                        (&euro; <%= esc(vo.getPrezzoAcquisto()) %> cad.)
                    </li>
                <% } %>
            </ul>

            <% if (o.getRicetta() != null) { %>
                <p class="order-meta"><small><strong>Ricetta NRE associata:</strong> <%= esc(o.getRicetta().getCodiceNRE()) %></small></p>
            <% } %>

            <% if (o.getDataRitiro() != null) { %>
                <p class="order-meta"><small><strong>Ritirato il:</strong> <%= esc(o.getDataRitiro()) %></small></p>
            <% } %>

            <div class="order-footer">
                <strong>Totale: &euro; <%= esc(o.getTotale()) %></strong>
                <% if (annullabile) { %>
                    <form action="<%= ctx %>/orders/cancel" method="post">
                        <input type="hidden" name="idOrdine" value="<%= o.getId() %>">
                        <button type="submit" class="btn-danger">Annulla Ordine</button>
                    </form>
                <% } %>
            </div>
        </div>
        <% } %>
    <% } %>
</div>
</body>
</html>
