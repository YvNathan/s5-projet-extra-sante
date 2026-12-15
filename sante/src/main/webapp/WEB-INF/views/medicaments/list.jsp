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
    List<Medicament> medicaments = (List<Medicament>) request.getAttribute("medicaments");
    List<FormeMedicament> formes = (List<FormeMedicament>) request.getAttribute("forme_medicaments");
    Medicament nouveau = (Medicament) request.getAttribute("nouveau");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Médicaments</title>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1>Médicaments (<%= medicaments.size() %>)</h1>

    <form method="post" action="<%= ctx %>/medicaments">
        <% if (error != null) { %><p style="color: red;"><%= esc(error) %></p><% } %>
        <input type="text" name="nom" placeholder="Nom *" value="<%= esc(nouveau.getNom()) %>" required>
        <select name="forme.id">
            <option value="">-- Forme --</option>
            <% Integer idFormeChoisie = nouveau.getForme() == null ? null : nouveau.getForme().getId();
            for (FormeMedicament f : formes) { %>
                <option value="<%= f.getId() %>" <%= f.getId().equals(idFormeChoisie) ? "selected" : "" %>><%= esc(f.getNom()) %></option>
            <% } %>
        </select>
        <input type="text" name="dosage" placeholder="Dosage (500 mg...)" value="<%= esc(nouveau.getDosage()) %>">
        <button type="submit">Ajouter</button>
    </form>

    <table border="1" cellpadding="6" cellspacing="0" style="margin-top: 1em;">
        <thead><tr><th>Nom</th><th>Forme</th><th>Dosage</th></tr></thead>
        <tbody>
        <% if (medicaments.isEmpty()) { %>
            <tr><td colspan="3">Aucun médicament.</td></tr>
        <% } for (Medicament m : medicaments) { %>
            <tr><td><%= esc(m.getNom()) %></td><td><%= esc(m.getForme() == null ? null : m.getForme().getNom()) %></td><td><%= esc(m.getDosage()) %></td></tr>
        <% } %>
        </tbody>
    </table>
</body>
</html>
