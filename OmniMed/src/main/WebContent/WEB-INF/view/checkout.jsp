<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Collection" %>
<%@ page import="it.unisa.omnimed.cartorder.entity.Carrello" %>
<%@ page import="it.unisa.omnimed.cartorder.entity.VoceCarrello" %>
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
    Carrello carrello = (Carrello) request.getAttribute("carrello");
    String errore = (String) request.getAttribute("errore");
    Collection<VoceCarrello> voci = (carrello != null) ? carrello.getVoci() : null;

    boolean richiedeRicetta = false;
    if (voci != null) {
        for (VoceCarrello v : voci) {
            if ("Etico".equalsIgnoreCase(v.getFarmaco().getTipologia())) {
                richiedeRicetta = true;
                break;
            }
        }
    }
%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>OmniMed - Checkout Ordine</title>
    <link rel="stylesheet" href="<%= ctx %>/css/checkout.css">
</head>
<body>
<div class="container">
    <h1>Conferma e Pagamento Ordine</h1>

    <% if (errore != null && !errore.isBlank()) { %>
        <div class="alert-error"><%= esc(errore) %></div>
    <% } %>

    <% if (voci == null || voci.isEmpty()) { %>
        <p>Il carrello è vuoto. Impossibile procedere con l'ordine.</p>
        <a href="<%= ctx %>/cart" class="btn-link">Torna al Carrello</a>
    <% } else { %>
        <h3>Riepilogo Articoli</h3>
        <ul class="summary-list">
            <% for (VoceCarrello v : voci) { %>
                <li>
                    <strong><%= esc(v.getFarmaco().getNome()) %></strong>
                    (x<%= v.getQuantita() %>) - &euro; <%= esc(v.getSubtotale()) %>
                    [<%= esc(v.getFarmaco().getTipologia()) %>]
                </li>
            <% } %>
        </ul>
        <p class="checkout-total"><strong>Totale da addebitare: &euro; <%= esc(carrello.getTotale()) %></strong></p>

        <form action="<%= ctx %>/orders/create" method="post">
            <% if (richiedeRicetta) { %>
                <div class="alert-warn">
                    Il carrello contiene farmaci con obbligo di prescrizione (<strong>Etici</strong>). Inserisci i dati della ricetta NRE.
                </div>
            <% } else { %>
                <p class="otc-note"><small>Solo farmaci OTC presenti: la ricetta NRE è facoltativa.</small></p>
            <% } %>

            <div class="form-group">
                <label for="codiceNRE">Codice NRE (15 caratteri)</label>
                <input type="text" id="codiceNRE" name="codiceNRE" maxlength="15"
                       placeholder="Es. 1500A1234567890" <%= richiedeRicetta ? "required" : "" %>>
            </div>

            <div class="form-group">
                <label for="codFisPaziente">Codice Fiscale Paziente</label>
                <input type="text" id="codFisPaziente" name="codFisPaziente" maxlength="16"
                       placeholder="Es. RSSLCU00A01H703A" <%= richiedeRicetta ? "required" : "" %>>
            </div>

            <div class="form-group">
                <label for="scadenza">Data di Scadenza Ricetta</label>
                <input type="date" id="scadenza" name="scadenza" <%= richiedeRicetta ? "required" : "" %>>
            </div>

            <div class="checkout-actions">
                <a href="<%= ctx %>/cart" class="btn-link">Torna al Carrello</a>
                <button type="submit" class="btn-success">Paga e Invia Ordine</button>
            </div>
        </form>
    <% } %>
</div>
</body>
</html>
