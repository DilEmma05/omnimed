<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Collection" %>
<%@ page import="it.unisa.omnimed.cartorder.entity.Carrello" %>
<%@ page import="it.unisa.omnimed.cartorder.entity.VoceCarrello" %>
<%@ page import="it.unisa.omnimed.catalog.entity.Farmaco" %>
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
%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>OmniMed - Il tuo Carrello</title>
    <link rel="stylesheet" href="<%= ctx %>/css/cart.css">
</head>
<body>
<div class="container">
    <nav class="main-nav">
        <a href="<%= ctx %>/cart">Carrello</a>
        <a href="<%= ctx %>/orders">I miei Ordini</a>
    </nav>

    <h1>Carrello Farmacia</h1>

    <% if (errore != null && !errore.isBlank()) { %>
        <div class="alert-error"><%= esc(errore) %></div>
    <% } %>

    <% if (voci == null || voci.isEmpty()) { %>
        <p>Il tuo carrello è attualmente vuoto.</p>
    <% } else { %>
        <div class="table-responsive">
            <table class="cart-table">
                <thead>
                    <tr>
                        <th>Farmaco</th>
                        <th>Tipologia</th>
                        <th>Prezzo Unitario</th>
                        <th>Quantità</th>
                        <th>Subtotale</th>
                        <th>Azioni</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (VoceCarrello voce : voci) {
                        Farmaco f = voce.getFarmaco();
                        boolean isEtico = "Etico".equalsIgnoreCase(f.getTipologia());
                    %>
                    <tr>
                        <td>
                            <strong><%= esc(f.getNome()) %></strong><br>
                            <small><%= esc(f.getPrincipioAttivo()) %></small>
                        </td>
                        <td>
                            <span class="<%= isEtico ? "badge-etico" : "badge-otc" %>">
                                <%= esc(f.getTipologia()) %>
                            </span>
                        </td>
                        <td>&euro; <%= esc(f.getPrezzoUnitario()) %></td>
                        <td>
                            <form action="<%= ctx %>/cart/update" method="post" class="inline-form">
                                <input type="hidden" name="idFarmaco" value="<%= f.getId() %>">
                                <input type="number" name="quantita" value="<%= voce.getQuantita() %>"
                                       min="1" max="<%= f.getQuantitaDisponibile() %>" class="qty-input">
                                <button type="submit" class="btn btn-secondary">Aggiorna</button>
                            </form>
                        </td>
                        <td>&euro; <%= esc(voce.getSubtotale()) %></td>
                        <td>
                            <form action="<%= ctx %>/cart/remove" method="post" class="inline-block-form">
                                <input type="hidden" name="idFarmaco" value="<%= f.getId() %>">
                                <button type="submit" class="btn btn-danger">Rimuovi</button>
                            </form>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>

        <div class="actions-bar">
            <form action="<%= ctx %>/cart/clear" method="post">
                <button type="submit" class="btn btn-danger">Svuota Carrello</button>
            </form>
            <div class="checkout-summary">
                <strong class="total-price">Totale: &euro; <%= esc(carrello.getTotale()) %></strong>
                <a href="<%= ctx %>/orders/checkout" class="btn btn-primary">Procedi al Checkout</a>
            </div>
        </div>
    <% } %>

    <div class="quick-add">
        <h3>Aggiunta Rapida Farmaco (per test funzionale)</h3>
        <form action="<%= ctx %>/cart/add" method="post" class="quick-add-form">
            <label>
                ID Farmaco:
                <input type="number" name="idFarmaco" required min="1" class="id-input">
            </label>
            <label>
                Quantità:
                <input type="number" name="quantita" value="1" required min="1" class="qty-input">
            </label>
            <button type="submit" class="btn btn-primary">Aggiungi al Carrello</button>
        </form>
    </div>
</div>
</body>
</html>
