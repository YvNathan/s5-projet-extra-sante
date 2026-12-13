package itu.s5.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationContext;

import itu.myframework.annotation.APIMethod;
import itu.myframework.annotation.Controller;
import itu.myframework.annotation.PathVariable;
import itu.myframework.annotation.URL;
import itu.myframework.routing.ResponseEntity;
import itu.s5.model.Patient;
import itu.s5.service.PatientService;

@Controller
@URL("/api/patients")
public class PatientApiController {

    @APIMethod
    @URL("")
    public ResponseEntity<List<Patient>> getAll(ApplicationContext ctx) throws Exception {
        PatientService service = ctx.getBean(PatientService.class);
        return ResponseEntity.ok(service.findAll());
    }

    @APIMethod
    @URL("/{id}")
    public ResponseEntity<?> getById(@PathVariable("id") Integer id, ApplicationContext ctx) throws Exception {
        PatientService service = ctx.getBean(PatientService.class);
        Patient patient = service.findById(id);
        if (patient == null) {
            return ResponseEntity.status(404, Map.of("error", "Patient introuvable (id=" + id + ")"));
        }
        return ResponseEntity.ok(toJson(patient, service.getQrCodeUrl(id)));
    }

    private Map<String, Object> toJson(Patient p, String qrCodeUrl) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", p.getId());
        json.put("nom", p.getNom());
        json.put("prenom", p.getPrenom());
        json.put("dateNaissance", p.getDateNaissance() == null ? null : p.getDateNaissance().toString());
        json.put("sexe", p.getSexe());
        json.put("telephone", p.getTelephone());
        json.put("email", p.getEmail());
        json.put("adresse", p.getAdresse());
        json.put("groupeSanguin", p.getGroupeSanguin());
        json.put("qrCodeUrl", qrCodeUrl);
        return json;
    }
}
