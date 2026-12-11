<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, itu.s5.model.Consultation, itu.s5.model.Patient" %>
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
    List<Consultation> consultations = (List<Consultation>) request.getAttribute("consultations");
    Patient patient = (Patient) request.getAttribute("patient");
    String titre = patient == null ? "Consultations"
            : "Consultations de " + patient.getPrenom() + " " + patient.getNom();
    String lienNouvelle = ctx + "/consultations/new" + (patient == null ? "" : "?patient=" + patient.getId());
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title><%= esc(titre) %></title>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1><%= esc(titre) %> (<%= consultations == null ? 0 : consultations.size() %>)</h1>

    <p><a href="<%= lienNouvelle %>">+ Nouvelle consultation</a></p>

    <table border="1" cellpadding="6" cellspacing="0">
        <thead>
            <tr>
                <th>Date</th>
                <% if (patient == null) { %><th>Patient</th><% } %>
                <th>Médecin</th>
                <th>Établissement</th>
                <th>Motif</th>
                <th></th>
            </tr>
        </thead>
        <tbody>
        <% if (consultations == null || consultations.isEmpty()) { %>
            <tr><td colspan="<%= patient == null ? 6 : 5 %>">Aucune consultation.</td></tr>
        <% } else {
            for (Consultation c : consultations) { %>
            <tr>
                <td><%= esc(c.getDateConsultation()) %></td>
                <% if (patient == null) { %>
                <td><%= esc(c.getPatient().getNom()) %> <%= esc(c.getPatient().getPrenom()) %></td>
                <% } %>
                <td>Dr <%= esc(c.getMedecin().getNom()) %> <%= esc(c.getMedecin().getPrenom()) %></td>
                <td><%= esc(c.getEtablissement().getNom()) %></td>
                <td><%= esc(c.getMotif()) %></td>
                <td><a href="<%= ctx %>/consultations/<%= c.getId() %>">Voir</a></td>
            </tr>
        <%  }
        } %>
        </tbody>
    </table>
</body>
</html>
