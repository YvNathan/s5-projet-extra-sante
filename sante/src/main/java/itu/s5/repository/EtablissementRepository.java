package itu.s5.repository;

import java.sql.Connection;
import java.util.List;

import org.springframework.stereotype.Repository;

import itu.dao.GeneriqueDAO;
import itu.s5.model.Etablissement;

@Repository
public class EtablissementRepository {

    public Etablissement findById(int id) throws Exception {
        return GeneriqueDAO.findById(Etablissement.class, id);
    }

    public List<Etablissement> findWhere(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWhere(Etablissement.class, clause, params);
    }

    public void save(Etablissement entity) throws Exception {
        GeneriqueDAO.save(entity);
    }

    public void save(Connection connex, Etablissement entity) throws Exception {
        GeneriqueDAO.save(connex, entity);
    }
}
