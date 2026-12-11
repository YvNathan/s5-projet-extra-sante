package itu.s5.service;

import java.util.List;

import org.springframework.stereotype.Service;

import itu.s5.model.Etablissement;
import itu.s5.repository.EtablissementRepository;

@Service
public class EtablissementService {
    private final EtablissementRepository etablissementRepository;

    public EtablissementService(EtablissementRepository etablissementRepository) {
        this.etablissementRepository = etablissementRepository;
    }

    public List<Etablissement> findAll() throws Exception {
        return etablissementRepository.findWhere("ORDER BY nom");
    }

    public Etablissement findById(int id) throws Exception {
        return etablissementRepository.findById(id);
    }

    public Etablissement create(Etablissement etablissement) throws Exception {
        if (etablissement == null || Validation.isBlank(etablissement.getNom())) {
            throw new IllegalArgumentException("Le nom de l'établissement est obligatoire");
        }
        etablissement.setId(null);
        etablissementRepository.save(etablissement);
        return etablissement;
    }
}
