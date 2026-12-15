<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.ArrayList, itu.s5.model.*" %>
<%!
    private String esc(Object v) {
        if (v == null) return "";
        return v.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String ligne(LigneOrdonnance l, List<Medicament> medicaments) {
        Integer idMed = l.getMedicament() == null ? null : l.getMedicament().getId();
        StringBuilder sb = new StringBuilder("<tr class=\"ligne\">");
        sb.append("<td><select data-name=\"medicament.id\"><option value=\"\">-- Choisir --</option>");
        for (Medicament m : medicaments) {
            sb.append("<option value=\"").append(m.getId()).append('"')
              .append(m.getId().equals(idMed) ? " selected" : "").append('>')
              .append(esc(m.getNom())).append(' ').append(esc(m.getDosage()))
              .append(m.getForme() == null ? "" : " (" + esc(m.getForme().getNom()) + ")")
              .append("</option>");
        }
        sb.append("</select></td>");
        sb.append("<td><input type=\"text\" data-name=\"posologie\" maxlength=\"255\" size=\"30\" value=\"")
          .append(esc(l.getPosologie())).append("\"></td>");
        sb.append("<td><input type=\"number\" data-name=\"dureeJours\" min=\"1\" style=\"width: 5em;\" value=\"")
          .append(l.getDureeJours() == null ? "" : l.getDureeJours()).append("\"></td>");
        sb.append("<td><input type=\"number\" data-name=\"quantite\" min=\"1\" style=\"width: 5em;\" value=\"")
          .append(l.getQuantite() == null ? "" : l.getQuantite()).append("\"></td>");
        sb.append("<td><input type=\"text\" data-name=\"instructions\" size=\"25\" value=\"")
          .append(esc(l.getInstructions())).append("\"></td>");
        sb.append("<td><button type=\"button\" class=\"retirer\">Retirer</button></td>");
        return sb.append("</tr>").toString();
    }
%>
<%
    String ctx = request.getContextPath();
    Consultation c = (Consultation) request.getAttribute("consultation");
    Ordonnance o = (Ordonnance) request.getAttribute("ordonnance");
    List<Medicament> medicaments = (List<Medicament>) request.getAttribute("medicaments");
    String error = (String) request.getAttribute("error");
    List<LigneOrdonnance> lignes = o.getLignes() == null || o.getLignes().isEmpty()
            ? new ArrayList<>(List.of(new LigneOrdonnance())) : o.getLignes();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Nouvelle ordonnance</title>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1>Nouvelle ordonnance</h1>
    <p>
        Consultation du <%= esc(c.getDateConsultation()) %> —
        <%= esc(c.getPatient().getNom()) %> <%= esc(c.getPatient().getPrenom()) %>,
        Dr <%= esc(c.getMedecin().getNom()) %> <%= esc(c.getMedecin().getPrenom()) %>
        (<a href="<%= ctx %>/consultations/<%= c.getId() %>">retour à la consultation</a>)
    </p>

    <% if (error != null) { %>
        <p style="color: red;"><%= esc(error) %></p>
    <% } %>

    <form method="post" action="<%= ctx %>/consultations/<%= c.getId() %>/ordonnances" id="form-ordonnance">
        <table border="1" cellpadding="6" cellspacing="0">
            <thead>
                <tr>
                    <th>Médicament *</th><th>Posologie *</th><th>Durée (jours)</th>
                    <th>Quantité</th><th>Instructions</th><th></th>
                </tr>
            </thead>
            <tbody id="lignes">
                <% for (LigneOrdonnance l : lignes) { %><%= ligne(l, medicaments) %><% } %>
            </tbody>
        </table>
        <p><button type="button" id="ajouter">+ Ajouter un médicament</button></p>

        <p>
            <label>Remarque</label><br>
            <textarea name="remarque" rows="3" cols="60"><%= esc(o.getRemarque()) %></textarea>
        </p>
        <button type="submit">Enregistrer l'ordonnance</button>
    </form>

    <template id="modele-ligne"><%= ligne(new LigneOrdonnance(), medicaments) %></template>

    <script>
        (function () {
            const corps = document.getElementById('lignes');

            function renumeroter() {
                corps.querySelectorAll('tr.ligne').forEach((tr, i) => {
                    tr.querySelectorAll('[data-name]').forEach(champ => {
                        champ.name = 'lignes[' + i + '].' + champ.dataset.name;
                    });
                });
            }

            document.getElementById('ajouter').addEventListener('click', () => {
                const modele = document.getElementById('modele-ligne').content.cloneNode(true);
                corps.appendChild(modele);
                renumeroter();
            });

            corps.addEventListener('click', (event) => {
                if (!event.target.classList.contains('retirer')) return;
                event.target.closest('tr').remove();
                if (!corps.querySelector('tr.ligne')) {
                    document.getElementById('ajouter').click();
                }
                renumeroter();
            });

            renumeroter();
        })();
    </script>
</body>
</html>
