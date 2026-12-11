package itu.s5.repository;

import java.sql.Connection;
import java.util.List;

import org.springframework.stereotype.Repository;

import itu.dao.GeneriqueDAO;
import itu.s5.model.Ordonnance;

@Repository
public class OrdonnanceRepository {

    public Ordonnance findById(int id) throws Exception {
        return GeneriqueDAO.findById(Ordonnance.class, id);
    }

    public List<Ordonnance> findWhere(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWhere(Ordonnance.class, clause, params);
    }

    public void save(Ordonnance entity) throws Exception {
        GeneriqueDAO.save(entity);
    }

    public void save(Connection connex, Ordonnance entity) throws Exception {
        GeneriqueDAO.save(connex, entity);
    }

    public List<Ordonnance> findByConsultation(int idConsultation) throws Exception {
        List<Ordonnance> ordonnances = findWhere("WHERE id_consultation = ? ORDER BY id", idConsultation);
        GeneriqueDAO.loadCollections(ordonnances, "lignes");
        return ordonnances;
    }
}
