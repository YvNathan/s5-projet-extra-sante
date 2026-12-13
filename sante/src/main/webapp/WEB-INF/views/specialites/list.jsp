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
    List<Specialite> specialites = (List<Specialite>) request.getAttribute("specialites");
    Specialite nouveau = (Specialite) request.getAttribute("nouveau");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Spécialités</title>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1>Spécialités (<%= specialites.size() %>)</h1>

    <form method="post" action="<%= ctx %>/specialites">
        <% if (error != null) { %><p style="color: red;"><%= esc(error) %></p><% } %>
        <input type="text" name="libelle" placeholder="Libellé *" value="<%= esc(nouveau.getLibelle()) %>" required>
        <button type="submit">Ajouter</button>
    </form>

    <ul>
    <% for (Specialite s : specialites) { %>
        <li><%= esc(s.getLibelle()) %></li>
    <% } %>
    </ul>
</body>
</html>
