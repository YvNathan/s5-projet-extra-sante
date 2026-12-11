<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.Objects, itu.s5.model.*" %>
<%!
    private String esc(Object v) {
        if (v == null) return "";
        return v.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
%>
<%
    String ctx = request.getContextPath();
    List<Medecin> medecins = (List<Medecin>) request.getAttribute("medecins");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Médecins</title>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1>Médecins (<%= medecins.size() %>)</h1>

    <p><a href="<%= ctx %>/medecins/new">+ Nouveau médecin</a></p>

    <table border="1" cellpadding="6" cellspacing="0">
        <thead>
            <tr><th>Nom</th><th>Prénom</th><th>Spécialité</th><th>Établissements</th><th>Téléphone</th><th>Email</th></tr>
        </thead>
        <tbody>
        <% if (medecins.isEmpty()) { %>
            <tr><td colspan="6">Aucun médecin.</td></tr>
        <% } for (Medecin m : medecins) {
            StringBuilder etabs = new StringBuilder();
            if (m.getEtablissements() != null) {
                for (Etablissement e : m.getEtablissements()) {
                    if (etabs.length() > 0) etabs.append(", ");
                    etabs.append(e.getNom());
                }
            } %>
            <tr>
                <td><%= esc(m.getNom()) %></td>
                <td><%= esc(m.getPrenom()) %></td>
                <td><%= m.getSpecialite() == null ? "" : esc(m.getSpecialite().getLibelle()) %></td>
                <td><%= esc(etabs) %></td>
                <td><%= esc(m.getTelephone()) %></td>
                <td><%= esc(m.getEmail()) %></td>
            </tr>
        <% } %>
        </tbody>
    </table>
</body>
</html>
