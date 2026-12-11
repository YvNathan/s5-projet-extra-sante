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
    List<Etablissement> etablissements = (List<Etablissement>) request.getAttribute("etablissements");
    Etablissement nouveau = (Etablissement) request.getAttribute("nouveau");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Établissements</title>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1>Établissements (<%= etablissements.size() %>)</h1>

    <form method="post" action="<%= ctx %>/etablissements">
        <fieldset style="max-width: 560px;">
            <legend>Nouvel établissement</legend>
            <% if (error != null) { %><p style="color: red;"><%= esc(error) %></p><% } %>
            <p><label>Nom *</label><br>
                <input type="text" name="nom" value="<%= esc(nouveau.getNom()) %>" required></p>
            <p><label>Adresse</label><br>
                <textarea name="adresse" rows="2" cols="40"><%= esc(nouveau.getAdresse()) %></textarea></p>
            <p><label>Téléphone</label><br>
                <input type="text" name="telephone" value="<%= esc(nouveau.getTelephone()) %>"></p>
            <button type="submit">Ajouter</button>
        </fieldset>
    </form>

    <table border="1" cellpadding="6" cellspacing="0" style="margin-top: 1em;">
        <thead><tr><th>Nom</th><th>Adresse</th><th>Téléphone</th></tr></thead>
        <tbody>
        <% if (etablissements.isEmpty()) { %>
            <tr><td colspan="3">Aucun établissement.</td></tr>
        <% } for (Etablissement e : etablissements) { %>
            <tr><td><%= esc(e.getNom()) %></td><td><%= esc(e.getAdresse()) %></td><td><%= esc(e.getTelephone()) %></td></tr>
        <% } %>
        </tbody>
    </table>
</body>
</html>
