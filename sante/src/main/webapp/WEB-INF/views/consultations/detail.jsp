<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, itu.s5.model.*" %>
<%!
    private String esc(Object v) {
        if (v == null) return "";
        return v.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String mesure(Object v, String unite) {
        if (v == null) return "—";
        String s = v instanceof java.math.BigDecimal ? ((java.math.BigDecimal) v).stripTrailingZeros().toPlainString() : v.toString();
        return esc(s) + " " + unite;
    }
%>
<%
    String ctx = request.getContextPath();
    Consultation c = (Consultation) request.getAttribute("consultation");
    Patient patient = c.getPatient();
    Medecin medecin = c.getMedecin();
    List<Ordonnance> ordonnances = c.getOrdonnances();
    String tension = c.getTensionSystolique() == null && c.getTensionDiastolique() == null ? "—"
            : (c.getTensionSystolique() == null ? "?" : c.getTensionSystolique()) + " / "
              + (c.getTensionDiastolique() == null ? "?" : c.getTensionDiastolique()) + " mmHg";
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Consultation #<%= c.getId() %></title>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1>Consultation du <%= esc(c.getDateConsultation()) %></h1>

    <table border="1" cellpadding="6" cellspacing="0">
        <tr><th align="left">Patient</th>
            <td><%= esc(patient.getNom()) %> <%= esc(patient.getPrenom()) %>
                (<a href="<%= ctx %>/patients/<%= patient.getId() %>/consultations">historique</a>)</td></tr>
        <tr><th align="left">Médecin</th>
            <td>Dr <%= esc(medecin.getNom()) %> <%= esc(medecin.getPrenom()) %>
                <% if (medecin.getSpecialite() != null) { %>(<%= esc(medecin.getSpecialite().getLibelle()) %>)<% } %></td></tr>
        <tr><th align="left">Établissement</th><td><%= esc(c.getEtablissement().getNom()) %></td></tr>
        <tr><th align="left">Motif</th><td><%= esc(c.getMotif()) %></td></tr>
    </table>

    <h2>Paramètres</h2>
    <table border="1" cellpadding="6" cellspacing="0">
        <tr><th align="left">Température</th><td><%= mesure(c.getTemperature(), "°C") %></td></tr>
        <tr><th align="left">Tension</th><td><%= esc(tension) %></td></tr>
        <tr><th align="left">Pulsation</th><td><%= mesure(c.getPulsation(), "battements/min") %></td></tr>
        <tr><th align="left">Poids</th><td><%= mesure(c.getPoids(), "kg") %></td></tr>
    </table>

    <h2>Ordonnances (<%= ordonnances == null ? 0 : ordonnances.size() %>)</h2>
    <p><a href="<%= ctx %>/consultations/<%= c.getId() %>/ordonnances/new">+ Ajouter une ordonnance</a></p>

    <% if (ordonnances != null) {
        int numero = 1;
        for (Ordonnance o : ordonnances) { %>
        <h3>Ordonnance <%= numero++ %></h3>
        <% if (o.getRemarque() != null && !o.getRemarque().isBlank()) { %>
            <p><em><%= esc(o.getRemarque()) %></em></p>
        <% } %>
        <table border="1" cellpadding="6" cellspacing="0">
            <thead>
                <tr><th>Médicament</th><th>Posologie</th><th>Durée</th><th>Quantité</th><th>Instructions</th></tr>
            </thead>
            <tbody>
            <% for (LigneOrdonnance l : o.getLignes()) {
                Medicament m = l.getMedicament(); %>
                <tr>
                    <td><%= esc(m.getNom()) %> <%= esc(m.getDosage()) %> <%= m.getForme() == null ? "" : "(" + esc(m.getForme().getNom()) + ")" %></td>
                    <td><%= esc(l.getPosologie()) %></td>
                    <td><%= l.getDureeJours() == null ? "" : l.getDureeJours() + " j" %></td>
                    <td><%= l.getQuantite() == null ? "" : l.getQuantite() %></td>
                    <td><%= esc(l.getInstructions()) %></td>
                </tr>
            <% } %>
            </tbody>
        </table>
    <%  }
    } %>
</body>
</html>
