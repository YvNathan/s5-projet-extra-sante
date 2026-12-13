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
        <input type="text" name="forme" placeholder="Forme (comprimé, sirop...)" value="<%= esc(nouveau.getForme()) %>">
        <input type="text" name="dosage" placeholder="Dosage (500 mg...)" value="<%= esc(nouveau.getDosage()) %>">
        <button type="submit">Ajouter</button>
    </form>

    <table border="1" cellpadding="6" cellspacing="0" style="margin-top: 1em;">
        <thead><tr><th>Nom</th><th>Forme</th><th>Dosage</th></tr></thead>
        <tbody>
        <% if (medicaments.isEmpty()) { %>
            <tr><td colspan="3">Aucun médicament.</td></tr>
        <% } for (Medicament m : medicaments) { %>
            <tr><td><%= esc(m.getNom()) %></td><td><%= esc(m.getForme()) %></td><td><%= esc(m.getDosage()) %></td></tr>
        <% } %>
        </tbody>
    </table>
</body>
</html>
