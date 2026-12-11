package itu.s5.repository;

import java.sql.Connection;
import java.util.List;

import org.springframework.stereotype.Repository;

import itu.dao.GeneriqueDAO;
import itu.s5.model.LigneOrdonnance;

@Repository
public class LigneOrdonnanceRepository {

    public LigneOrdonnance findById(int id) throws Exception {
        return GeneriqueDAO.findById(LigneOrdonnance.class, id);
    }

    public List<LigneOrdonnance> findWhere(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWhere(LigneOrdonnance.class, clause, params);
    }

    public void save(LigneOrdonnance entity) throws Exception {
        GeneriqueDAO.save(entity);
    }

    public void save(Connection connex, LigneOrdonnance entity) throws Exception {
        GeneriqueDAO.save(connex, entity);
    }
}
