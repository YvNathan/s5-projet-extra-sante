package itu.s5.service;

import java.util.List;

import org.springframework.stereotype.Service;

import itu.myframework.config.AppProperties;

import itu.s5.model.Patient;
import itu.s5.repository.PatientRepository;

@Service
public class PatientService {
    private final QrCodeEventPublisher qrCodeEventPublisher;
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository, QrCodeEventPublisher qrCodeEventPublisher) {
        this.patientRepository = patientRepository;
        this.qrCodeEventPublisher = qrCodeEventPublisher;
    }

    public List<Patient> findAll() throws Exception {
        return patientRepository.findAll();
    }

    public Patient findById(Integer id) throws Exception {
        return patientRepository.findById(id);
    }

    public Patient create(Patient patient) throws Exception {
        validate(patient);
        patient.setId(null);
        Patient saved = patientRepository.save(patient);
        if (saved.getId() != null) {
            qrCodeEventPublisher.publishPatientCreated(saved.getId());
        }
        return saved;
    }

    public Patient update(Integer id, Patient patient) throws Exception {
        Patient existing = patientRepository.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Patient introuvable (id=" + id + ")");
        }
        validate(patient);
        patient.setId(id);
        return patientRepository.update(patient);
    }

    public void delete(Integer id) throws Exception {
        patientRepository.deleteById(id);
        qrCodeEventPublisher.publishPatientDeleted(id);
    }

    public String getQrCodeUrl(int id) {
        String modele = AppProperties.get("cdn.qrcode.url", "http://localhost:78/patients/{id}/qrcode/{id}-qrcode.jpg");
        return modele.replace("{id}", String.valueOf(id));
    }

    private void validate(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Les données du patient sont obligatoires");
        }
        if (patient.getNom() == null || patient.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (patient.getPrenom() == null || patient.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }
        if (patient.getDateNaissance() == null) {
            throw new IllegalArgumentException("La date de naissance est obligatoire");
        }
        if (!"M".equals(patient.getSexe()) && !"F".equals(patient.getSexe())) {
            throw new IllegalArgumentException("Le sexe doit être 'M' ou 'F'");
        }
    }
}