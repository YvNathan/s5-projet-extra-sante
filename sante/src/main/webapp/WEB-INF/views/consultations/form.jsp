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

    private String num(Object v) {
        if (v == null) return "";
        if (v instanceof java.math.BigDecimal) return ((java.math.BigDecimal) v).toPlainString();
        return v.toString();
    }

    private Integer idOf(Object entity) {
        if (entity instanceof Patient) return ((Patient) entity).getId();
        if (entity instanceof Medecin) return ((Medecin) entity).getId();
        if (entity instanceof Etablissement) return ((Etablissement) entity).getId();
        return null;
    }

    private String selected(Integer a, Integer b) {
        return a != null && Objects.equals(a, b) ? " selected" : "";
    }
%>
<%
    String ctx = request.getContextPath();
    Consultation c = (Consultation) request.getAttribute("consultation");
    List<Patient> patients = (List<Patient>) request.getAttribute("patients");
    List<Medecin> medecins = (List<Medecin>) request.getAttribute("medecins");
    List<Etablissement> etablissements = (List<Etablissement>) request.getAttribute("etablissements");
    String error = (String) request.getAttribute("error");

    Integer idPatient = idOf(c.getPatient());
    Integer idMedecin = idOf(c.getMedecin());
    Integer idEtablissement = idOf(c.getEtablissement());
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Nouvelle consultation</title>
    <style>
        .etapes { display: flex; gap: 1em; margin-bottom: 1em; }
        .etapes span { padding: 4px 10px; border: 1px solid #999; border-radius: 4px; color: #777; }
        .etapes span.active { border-color: #000; color: #000; font-weight: bold; }
        fieldset { max-width: 560px; }
        .unite { color: #555; }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/views/_menu.jspf" %>

    <h1>Nouvelle consultation</h1>

    <% if (error != null) { %>
        <p style="color: red;"><%= esc(error) %></p>
    <% } %>

    <div class="etapes">
        <span id="indicateur-1">1. Consultation</span>
        <span id="indicateur-2">2. Paramètres du patient</span>
    </div>

    <form method="post" action="<%= ctx %>/consultations" id="form-consultation">
        <%-- Étape 1 : qui, où, quand, pourquoi --%>
        <fieldset id="etape-1">
            <legend>Consultation</legend>
            <p>
                <label>Patient *</label><br>
                <select name="patient.id" required>
                    <option value="">-- Choisir --</option>
                    <% for (Patient p : patients) { %>
                        <option value="<%= p.getId() %>"<%= selected(p.getId(), idPatient) %>>
                            <%= esc(p.getNom()) %> <%= esc(p.getPrenom()) %> (né(e) le <%= esc(p.getDateNaissance()) %>)
                        </option>
                    <% } %>
                </select>
            </p>
            <p>
                <label>Médecin *</label><br>
                <select name="medecin.id" id="medecin" required>
                    <option value="">-- Choisir --</option>
                    <% for (Medecin m : medecins) {
                        StringBuilder ids = new StringBuilder();
                        if (m.getEtablissements() != null) {
                            for (Etablissement e : m.getEtablissements()) {
                                if (ids.length() > 0) ids.append(',');
                                ids.append(e.getId());
                            }
                        } %>
                        <option value="<%= m.getId() %>" data-etablissements="<%= ids %>"<%= selected(m.getId(), idMedecin) %>>
                            Dr <%= esc(m.getNom()) %> <%= esc(m.getPrenom()) %>
                            <% if (m.getSpecialite() != null) { %>(<%= esc(m.getSpecialite().getLibelle()) %>)<% } %>
                        </option>
                    <% } %>
                </select>
            </p>
            <p>
                <label>Établissement *</label><br>
                <select name="etablissement.id" id="etablissement" required>
                    <option value="">-- Choisir d'abord le médecin --</option>
                    <% for (Etablissement e : etablissements) { %>
                        <option value="<%= e.getId() %>"<%= selected(e.getId(), idEtablissement) %>><%= esc(e.getNom()) %></option>
                    <% } %>
                </select>
            </p>
            <p>
                <label>Date *</label><br>
                <input type="date" name="dateConsultation" value="<%= esc(c.getDateConsultation()) %>" required>
            </p>
            <p>
                <label>Motif</label><br>
                <textarea name="motif" rows="3" cols="50"><%= esc(c.getMotif()) %></textarea>
            </p>
            <button type="button" id="suivant">Suivant →</button>
        </fieldset>

        <fieldset id="etape-2">
            <legend>Paramètres du patient</legend>
            <p>
                <label>Température</label><br>
                <input type="number" name="temperature" step="0.1" min="30" max="45" value="<%= num(c.getTemperature()) %>">
                <span class="unite">°C</span>
            </p>
            <p>
                <label>Tension (systolique / diastolique)</label><br>
                <input type="number" name="tensionSystolique" min="50" max="300" style="width: 6em;" value="<%= num(c.getTensionSystolique()) %>">
                /
                <input type="number" name="tensionDiastolique" min="30" max="200" style="width: 6em;" value="<%= num(c.getTensionDiastolique()) %>">
                <span class="unite">mmHg</span>
            </p>
            <p>
                <label>Pulsation</label><br>
                <input type="number" name="pulsation" min="20" max="250" value="<%= num(c.getPulsation()) %>">
                <span class="unite">battements/min</span>
            </p>
            <p>
                <label>Poids</label><br>
                <input type="number" name="poids" step="0.01" min="0.01" max="499.99" value="<%= num(c.getPoids()) %>">
                <span class="unite">kg</span>
            </p>
            <button type="button" id="precedent">← Précédent</button>
            <button type="submit">Enregistrer la consultation</button>
        </fieldset>
    </form>

    <script>
        (function () {
            const etapes = [document.getElementById('etape-1'), document.getElementById('etape-2')];
            const indicateurs = [document.getElementById('indicateur-1'), document.getElementById('indicateur-2')];

            function afficher(index) {
                etapes.forEach((etape, i) => etape.hidden = i !== index);
                indicateurs.forEach((ind, i) => ind.classList.toggle('active', i === index));
            }

            document.getElementById('suivant').addEventListener('click', () => {
                const champs = etapes[0].querySelectorAll('select, input, textarea');
                for (const champ of champs) {
                    if (!champ.reportValidity()) return;
                }
                afficher(1);
            });
            document.getElementById('precedent').addEventListener('click', () => afficher(0));

            const medecin = document.getElementById('medecin');
            const etablissement = document.getElementById('etablissement');

            function filtrerEtablissements() {
                const option = medecin.selectedOptions[0];
                const autorises = option && option.dataset.etablissements
                        ? option.dataset.etablissements.split(',') : [];
                for (const opt of etablissement.options) {
                    if (opt.value === '') continue;
                    const ok = autorises.includes(opt.value);
                    opt.hidden = !ok;
                    opt.disabled = !ok;
                }
                if (etablissement.selectedOptions[0] && etablissement.selectedOptions[0].disabled) {
                    etablissement.value = '';
                }
                if (autorises.length === 1) {
                    etablissement.value = autorises[0];
                }
                etablissement.options[0].textContent = medecin.value
                        ? '-- Choisir --' : "-- Choisir d'abord le médecin --";
            }

            medecin.addEventListener('change', filtrerEtablissements);
            filtrerEtablissements();
            afficher(0);
        })();
    </script>
</body>
</html>
