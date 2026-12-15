package itu.s5.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import itu.dao.GeneriqueDAO;
import itu.s5.model.FormeMedicament;

@Repository
public class FormeMedicamentRepository {
    public List<FormeMedicament> findWhere(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWhere(FormeMedicament.class, clause, params);
    }
}
