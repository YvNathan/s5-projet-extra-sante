package itu.s5.repository;

import java.sql.Connection;
import java.util.List;

import org.springframework.stereotype.Repository;

import itu.dao.GeneriqueDAO;
import itu.s5.model.Specialite;

@Repository
public class SpecialiteRepository {

    public Specialite findById(int id) throws Exception {
        return GeneriqueDAO.findById(Specialite.class, id);
    }

    public List<Specialite> findWhere(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWhere(Specialite.class, clause, params);
    }

    public void save(Specialite entity) throws Exception {
        GeneriqueDAO.save(entity);
    }

    public void save(Connection connex, Specialite entity) throws Exception {
        GeneriqueDAO.save(connex, entity);
    }
}
