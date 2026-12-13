package itu.s5.service;

import java.util.List;

import org.springframework.stereotype.Service;

import itu.s5.model.Specialite;
import itu.s5.repository.SpecialiteRepository;

@Service
public class SpecialiteService {
    private final SpecialiteRepository specialiteRepository;

    public SpecialiteService(SpecialiteRepository specialiteRepository) {
        this.specialiteRepository = specialiteRepository;
    }

    public List<Specialite> findAll() throws Exception {
        return specialiteRepository.findWhere("ORDER BY libelle");
    }

    public Specialite create(Specialite specialite) throws Exception {
        if (specialite == null || Validation.isBlank(specialite.getLibelle())) {
            throw new IllegalArgumentException("Le libellé de la spécialité est obligatoire");
        }
        specialite.setId(null);
        specialite.setLibelle(specialite.getLibelle().trim());
        specialiteRepository.save(specialite);
        return specialite;
    }
}
