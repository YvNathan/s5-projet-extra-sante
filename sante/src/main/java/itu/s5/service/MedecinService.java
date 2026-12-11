package itu.s5.service;

import java.sql.Connection;
import java.util.List;

import org.springframework.stereotype.Service;

import itu.connection.DBConnect;
import itu.s5.model.Etablissement;
import itu.s5.model.Medecin;
import itu.s5.repository.EtablissementRepository;
import itu.s5.repository.MedecinRepository;
import itu.s5.repository.SpecialiteRepository;

@Service
public class MedecinService {
    private final MedecinRepository medecinRepository;
    private final SpecialiteRepository specialiteRepository;
    private final EtablissementRepository etablissementRepository;

    public MedecinService(MedecinRepository medecinRepository, SpecialiteRepository specialiteRepository,
            EtablissementRepository etablissementRepository) {
        this.medecinRepository = medecinRepository;
        this.specialiteRepository = specialiteRepository;
        this.etablissementRepository = etablissementRepository;
    }

    public List<Medecin> findAll() throws Exception {
        List<Medecin> medecins = medecinRepository.findWithJoins("ORDER BY t0.nom, t0.prenom");
        medecinRepository.loadEtablissements(medecins);
        return medecins;
    }

    public Medecin findById(int id) throws Exception {
        List<Medecin> found = medecinRepository.findWithJoins("WHERE t0.id = ?", id);
        if (found.isEmpty()) {
            return null;
        }
        medecinRepository.loadEtablissements(found);
        return found.get(0);
    }

    public Medecin create(Medecin medecin) throws Exception {
        validate(medecin);
        medecin.setId(null);

        try (Connection connex = DBConnect.getConnection()) {
            connex.setAutoCommit(false);
            try {
                medecinRepository.save(connex, medecin);
                medecinRepository.syncEtablissements(connex, medecin);
                connex.commit();
            } catch (Exception e) {
                connex.rollback();
                throw e;
            }
        }
        return findById(medecin.getId());
    }

    private void validate(Medecin medecin) throws Exception {
        if (medecin == null) {
            throw new IllegalArgumentException("Les données du médecin sont obligatoires");
        }
        if (Validation.isBlank(medecin.getNom())) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (Validation.isBlank(medecin.getPrenom())) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }

        int idSpecialite = Validation.requireId(
                medecin.getSpecialite() == null ? null : medecin.getSpecialite().getId(), "La spécialité");
        if (specialiteRepository.findById(idSpecialite) == null) {
            throw new IllegalArgumentException("Spécialité introuvable (id=" + idSpecialite + ")");
        }

        List<Etablissement> etablissements = medecin.getEtablissements();
        if (etablissements == null || etablissements.isEmpty()) {
            throw new IllegalArgumentException("Le médecin doit exercer dans au moins un établissement");
        }
        for (Etablissement etablissement : etablissements) {
            int idEtablissement = Validation.requireId(
                    etablissement == null ? null : etablissement.getId(), "L'établissement");
            if (etablissementRepository.findById(idEtablissement) == null) {
                throw new IllegalArgumentException("Établissement introuvable (id=" + idEtablissement + ")");
            }
        }
    }
}
