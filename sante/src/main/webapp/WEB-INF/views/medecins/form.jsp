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
    Medecin m = (Medecin) request.getAttribute("medecin");
    List<Specialite> specialites = (List<Specialite>) request.getAttribute("specialites");
    List<Etablissement> etablissements = (List<Etablissement>) request.getAttribute("etablissements");
    String error = (String) request.getAttribute("error");

    Integer idSpecialite = m.getSpecialite() == null ? null : m.getSpecialite().getId();
    java.util.Set<Integer> coches = new java.util.HashSet<>();
    if (m.getEtablissements() != null) {
        for (Etablissement e : m.getEtablissements()) coches.add(e.getId());
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Nouveau médecin</title>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1>Nouveau médecin</h1>

    <% if (error != null) { %>
        <p style="color: red;"><%= esc(error) %></p>
    <% } %>

    <form method="post" action="<%= ctx %>/medecins">
        <p><label>Nom *</label><br>
            <input type="text" name="nom" value="<%= esc(m.getNom()) %>" required></p>
        <p><label>Prénom *</label><br>
            <input type="text" name="prenom" value="<%= esc(m.getPrenom()) %>" required></p>
        <p><label>Spécialité *</label><br>
            <select name="specialite.id" required>
                <option value="">-- Choisir --</option>
                <% for (Specialite s : specialites) { %>
                    <option value="<%= s.getId() %>"<%= Objects.equals(s.getId(), idSpecialite) ? " selected" : "" %>><%= esc(s.getLibelle()) %></option>
                <% } %>
            </select>
            <% if (specialites.isEmpty()) { %>
                <a href="<%= ctx %>/specialites">Ajouter une spécialité</a>
            <% } %>
        </p>
        <fieldset style="max-width: 400px;">
            <legend>Établissements où il exerce *</legend>
            <% if (etablissements.isEmpty()) { %>
                <a href="<%= ctx %>/etablissements">Ajouter un établissement</a>
            <% } for (Etablissement e : etablissements) { %>
                <label>
                    <input type="checkbox" name="etablissementIds" value="<%= e.getId() %>"<%= coches.contains(e.getId()) ? " checked" : "" %>>
                    <%= esc(e.getNom()) %>
                </label><br>
            <% } %>
        </fieldset>
        <p><label>Téléphone</label><br>
            <input type="text" name="telephone" value="<%= esc(m.getTelephone()) %>"></p>
        <p><label>Email</label><br>
            <input type="email" name="email" value="<%= esc(m.getEmail()) %>"></p>
        <button type="submit">Enregistrer</button>
        <a href="<%= ctx %>/medecins">Annuler</a>
    </form>
</body>
</html>
