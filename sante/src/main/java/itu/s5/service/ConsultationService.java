package itu.s5.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import itu.connection.DBConnect;
import itu.s5.model.Consultation;
import itu.s5.model.LigneOrdonnance;
import itu.s5.model.Ordonnance;
import itu.s5.repository.ConsultationRepository;
import itu.s5.repository.EtablissementRepository;
import itu.s5.repository.LigneOrdonnanceRepository;
import itu.s5.repository.MedecinRepository;
import itu.s5.repository.MedicamentRepository;
import itu.s5.repository.OrdonnanceRepository;
import itu.s5.repository.PatientRepository;

@Service
public class ConsultationService {
    private final ConsultationRepository consultationRepository;
    private final OrdonnanceRepository ordonnanceRepository;
    private final LigneOrdonnanceRepository ligneOrdonnanceRepository;
    private final PatientRepository patientRepository;
    private final MedecinRepository medecinRepository;
    private final EtablissementRepository etablissementRepository;
    private final MedicamentRepository medicamentRepository;

    public ConsultationService(ConsultationRepository consultationRepository,
            OrdonnanceRepository ordonnanceRepository,
            LigneOrdonnanceRepository ligneOrdonnanceRepository,
            PatientRepository patientRepository,
            MedecinRepository medecinRepository,
            EtablissementRepository etablissementRepository,
            MedicamentRepository medicamentRepository) {
        this.consultationRepository = consultationRepository;
        this.ordonnanceRepository = ordonnanceRepository;
        this.ligneOrdonnanceRepository = ligneOrdonnanceRepository;
        this.patientRepository = patientRepository;
        this.medecinRepository = medecinRepository;
        this.etablissementRepository = etablissementRepository;
        this.medicamentRepository = medicamentRepository;
    }

    public List<Consultation> findAll() throws Exception {
        return consultationRepository.findRecent();
    }

    public List<Consultation> findByPatient(int idPatient) throws Exception {
        return consultationRepository.findByPatient(idPatient);
    }

    public Consultation getDetail(int id) throws Exception {
        Consultation consultation = consultationRepository.findDetail(id);
        if (consultation == null) {
            return null;
        }
        List<Ordonnance> ordonnances = ordonnanceRepository.findByConsultation(id);
        for (Ordonnance ordonnance : ordonnances) {
            ordonnance.setConsultation(null);
            for (LigneOrdonnance ligne : ordonnance.getLignes()) {
                ligne.setOrdonnance(null);
            }
        }
        consultation.setOrdonnances(ordonnances);
        return consultation;
    }

    public Consultation create(Consultation consultation) throws Exception {
        if (consultation == null) {
            throw new IllegalArgumentException("Les données de la consultation sont obligatoires");
        }
        validate(consultation);

        consultation.setId(null);
        if (consultation.getDateConsultation() == null) {
            consultation.setDateConsultation(Date.valueOf(LocalDate.now()));
        }
        consultationRepository.save(consultation);
        return consultation;
    }

    public Ordonnance ajouterOrdonnance(int idConsultation, Ordonnance saisie) throws Exception {
        Consultation consultation = consultationRepository.findById(idConsultation);
        if (consultation == null) {
            throw new IllegalArgumentException("Consultation introuvable (id=" + idConsultation + ")");
        }
        Ordonnance ordonnance = normaliserOrdonnance(saisie);
        if (ordonnance == null) {
            throw new IllegalArgumentException("L'ordonnance doit contenir au moins un médicament");
        }
        validateOrdonnance(ordonnance);

        ordonnance.setId(null);
        ordonnance.setConsultation(consultation);
        ordonnance.setDateOrdonnance(new Timestamp(System.currentTimeMillis()));

        try (Connection connex = DBConnect.getConnection()) {
            connex.setAutoCommit(false);
            try {
                ordonnanceRepository.save(connex, ordonnance);
                for (LigneOrdonnance ligne : ordonnance.getLignes()) {
                    ligne.setId(null);
                    ligne.setOrdonnance(ordonnance);
                    ligneOrdonnanceRepository.save(connex, ligne);
                }
                connex.commit();
            } catch (Exception e) {
                connex.rollback();
                throw e;
            }
        }
        return ordonnance;
    }

    private Ordonnance normaliserOrdonnance(Ordonnance ordonnance) {
        if (ordonnance == null) {
            return null;
        }
        List<LigneOrdonnance> lignes = new ArrayList<>();
        if (ordonnance.getLignes() != null) {
            for (LigneOrdonnance ligne : ordonnance.getLignes()) {
                boolean vide = ligne == null
                        || ((ligne.getMedicament() == null || ligne.getMedicament().getId() == null)
                                && Validation.isBlank(ligne.getPosologie()));
                if (!vide) {
                    lignes.add(ligne);
                }
            }
        }
        ordonnance.setLignes(lignes);
        if (lignes.isEmpty() && Validation.isBlank(ordonnance.getRemarque())) {
            return null;
        }
        return ordonnance;
    }

    private void validate(Consultation c) throws Exception {
        int idPatient = Validation.requireId(c.getPatient() == null ? null : c.getPatient().getId(), "Le patient");
        int idMedecin = Validation.requireId(c.getMedecin() == null ? null : c.getMedecin().getId(), "Le médecin");
        int idEtablissement = Validation.requireId(
                c.getEtablissement() == null ? null : c.getEtablissement().getId(), "L'établissement");

        if (patientRepository.findById(idPatient) == null) {
            throw new IllegalArgumentException("Patient introuvable (id=" + idPatient + ")");
        }
        if (medecinRepository.findById(idMedecin) == null) {
            throw new IllegalArgumentException("Médecin introuvable (id=" + idMedecin + ")");
        }
        if (etablissementRepository.findById(idEtablissement) == null) {
            throw new IllegalArgumentException("Établissement introuvable (id=" + idEtablissement + ")");
        }
        if (!medecinRepository.exerceDans(idMedecin, idEtablissement)) {
            throw new IllegalArgumentException("Ce médecin n'exerce pas dans cet établissement");
        }

        Validation.checkRange(c.getTemperature(), "30", "45", "La température (°C)");
        Validation.checkRange(c.getTensionSystolique(), 50, 300, "La pression systolique (mmHg)");
        Validation.checkRange(c.getTensionDiastolique(), 30, 200, "La pression diastolique (mmHg)");
        Validation.checkRange(c.getPulsation(), 20, 250, "La pulsation (battements/min)");
        Validation.checkRange(c.getPoids(), "0.01", "499.99", "Le poids (kg)");
        if (c.getTensionSystolique() != null && c.getTensionDiastolique() != null
                && c.getTensionSystolique() <= c.getTensionDiastolique()) {
            throw new IllegalArgumentException("La pression systolique doit être supérieure à la diastolique");
        }
    }

    private void validateOrdonnance(Ordonnance ordonnance) throws Exception {
        if (ordonnance.getLignes().isEmpty()) {
            throw new IllegalArgumentException("L'ordonnance doit contenir au moins un médicament");
        }
        int numero = 1;
        for (LigneOrdonnance ligne : ordonnance.getLignes()) {
            String prefixe = "Ligne " + numero + " : ";
            int idMedicament = Validation.requireId(
                    ligne.getMedicament() == null ? null : ligne.getMedicament().getId(),
                    prefixe + "le médicament");
            if (medicamentRepository.findById(idMedicament) == null) {
                throw new IllegalArgumentException(prefixe + "médicament introuvable (id=" + idMedicament + ")");
            }
            if (Validation.isBlank(ligne.getPosologie())) {
                throw new IllegalArgumentException(prefixe + "la posologie est obligatoire");
            }
            if (ligne.getPosologie().length() > 255) {
                throw new IllegalArgumentException(prefixe + "la posologie dépasse 255 caractères");
            }
            Validation.checkPositive(ligne.getDureeJours(), prefixe + "la durée (jours)");
            Validation.checkPositive(ligne.getQuantite(), prefixe + "la quantité");
            numero++;
        }
    }
}
