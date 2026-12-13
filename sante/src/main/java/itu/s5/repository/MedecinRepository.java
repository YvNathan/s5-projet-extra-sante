package itu.s5.repository;

import java.sql.Connection;
import java.util.List;

import org.springframework.stereotype.Repository;

import itu.dao.GeneriqueDAO;
import itu.s5.model.Medecin;

@Repository
public class MedecinRepository {

    public Medecin findById(int id) throws Exception {
        return GeneriqueDAO.findById(Medecin.class, id);
    }

    public List<Medecin> findWhere(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWhere(Medecin.class, clause, params);
    }

    public void save(Medecin entity) throws Exception {
        GeneriqueDAO.save(entity);
    }

    public void save(Connection connex, Medecin entity) throws Exception {
        GeneriqueDAO.save(connex, entity);
    }

    public List<Medecin> findWithJoins(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWithJoins(Medecin.class, clause, params);
    }

    public void loadEtablissements(List<Medecin> medecins) throws Exception {
        GeneriqueDAO.loadCollections(medecins, "etablissements");
    }

    public void syncEtablissements(Connection connex, Medecin medecin) throws Exception {
        GeneriqueDAO.syncManyToMany(connex, medecin, "etablissements");
    }

    public boolean exerceDans(int idMedecin, int idEtablissement) throws Exception {
        List<itu.dao.SqlRow> rows = GeneriqueDAO.selectCustom(
                "SELECT COUNT(*) AS total FROM medecin_etablissement WHERE id_medecin = ? AND id_etablissement = ?",
                idMedecin, idEtablissement);
        return !rows.isEmpty() && rows.get(0).getLong("total") > 0;
    }
}
