package itu.s5.service;

import java.util.List;

import org.springframework.stereotype.Service;

import itu.s5.model.Medicament;
import itu.s5.repository.MedicamentRepository;

@Service
public class MedicamentService {
    private final MedicamentRepository medicamentRepository;

    public MedicamentService(MedicamentRepository medicamentRepository) {
        this.medicamentRepository = medicamentRepository;
    }

    public List<Medicament> findAll() throws Exception {
        return medicamentRepository.findWhere("ORDER BY nom, dosage");
    }

    public Medicament create(Medicament medicament) throws Exception {
        if (medicament == null || Validation.isBlank(medicament.getNom())) {
            throw new IllegalArgumentException("Le nom du médicament est obligatoire");
        }
        medicament.setId(null);
        medicamentRepository.save(medicament);
        return medicament;
    }
}
