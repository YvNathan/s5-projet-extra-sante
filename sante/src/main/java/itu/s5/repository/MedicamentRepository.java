package itu.s5.repository;

import java.sql.Connection;
import java.util.List;

import org.springframework.stereotype.Repository;

import itu.dao.GeneriqueDAO;
import itu.s5.model.Medicament;

@Repository
public class MedicamentRepository {

    public Medicament findById(int id) throws Exception {
        return GeneriqueDAO.findById(Medicament.class, id);
    }

    public List<Medicament> findWhere(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWhere(Medicament.class, clause, params);
    }

    public void save(Medicament entity) throws Exception {
        GeneriqueDAO.save(entity);
    }

    public void save(Connection connex, Medicament entity) throws Exception {
        GeneriqueDAO.save(connex, entity);
    }
}
