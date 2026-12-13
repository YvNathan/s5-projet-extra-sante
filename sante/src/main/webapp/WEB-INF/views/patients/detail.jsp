<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="itu.s5.model.Patient" %>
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
    Patient p = (Patient) request.getAttribute("patient");
    String qrCodeUrl = (String) request.getAttribute("qrCodeUrl");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title><%= esc(p.getPrenom()) %> <%= esc(p.getNom()) %></title>
    <style>
        .fiche { display: flex; gap: 2em; align-items: flex-start; }
        .qrcode { text-align: center; }
        .qrcode img { width: 200px; height: 200px; border: 1px solid #ccc; }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1><%= esc(p.getPrenom()) %> <%= esc(p.getNom()) %></h1>

    <p>
        <a href="<%= ctx %>/consultations/new?patient=<%= p.getId() %>">+ Nouvelle consultation</a> |
        <a href="<%= ctx %>/patients/<%= p.getId() %>/consultations">Historique des consultations</a> |
        <a href="<%= ctx %>/patients/<%= p.getId() %>/edit">Modifier</a>
    </p>

    <div class="fiche">
        <table border="1" cellpadding="6" cellspacing="0">
            <tr><th align="left">ID</th><td><%= p.getId() %></td></tr>
            <tr><th align="left">Nom</th><td><%= esc(p.getNom()) %></td></tr>
            <tr><th align="left">Prénom</th><td><%= esc(p.getPrenom()) %></td></tr>
            <tr><th align="left">Date de naissance</th><td><%= esc(p.getDateNaissance()) %></td></tr>
            <tr><th align="left">Sexe</th><td><%= esc(p.getSexe()) %></td></tr>
            <tr><th align="left">Téléphone</th><td><%= esc(p.getTelephone()) %></td></tr>
            <tr><th align="left">Email</th><td><%= esc(p.getEmail()) %></td></tr>
            <tr><th align="left">Adresse</th><td><%= esc(p.getAdresse()) %></td></tr>
            <tr><th align="left">Groupe sanguin</th><td><%= esc(p.getGroupeSanguin()) %></td></tr>
        </table>

        <div class="qrcode">
            <img src="<%= esc(qrCodeUrl) %>" alt="QR code du patient <%= p.getId() %>"
                 onerror="this.hidden = true; document.getElementById('qr-absent').hidden = false;">
            <p id="qr-absent" hidden>QR code pas encore disponible.</p>
            <p><small>QR code</small></p>
        </div>
    </div>
</body>
</html>
