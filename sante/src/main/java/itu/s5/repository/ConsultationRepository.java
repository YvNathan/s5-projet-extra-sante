package itu.s5.repository;

import java.sql.Connection;
import java.util.List;

import org.springframework.stereotype.Repository;

import itu.dao.GeneriqueDAO;
import itu.s5.model.Consultation;

@Repository
public class ConsultationRepository {

    public Consultation findById(int id) throws Exception {
        return GeneriqueDAO.findById(Consultation.class, id);
    }

    public List<Consultation> findWhere(String clause, Object... params) throws Exception {
        return GeneriqueDAO.findWhere(Consultation.class, clause, params);
    }

    public void save(Consultation entity) throws Exception {
        GeneriqueDAO.save(entity);
    }

    public void save(Connection connex, Consultation entity) throws Exception {
        GeneriqueDAO.save(connex, entity);
    }

    public Consultation findDetail(int id) throws Exception {
        List<Consultation> found = GeneriqueDAO.findWithJoins(Consultation.class, "WHERE t0.id = ?", id);
        return found.isEmpty() ? null : found.get(0);
    }

    public List<Consultation> findRecent() throws Exception {
        return GeneriqueDAO.findWithJoins(Consultation.class, "ORDER BY t0.date_consultation DESC, t0.id DESC");
    }

    public List<Consultation> findByPatient(int idPatient) throws Exception {
        return GeneriqueDAO.findWithJoins(Consultation.class,
                "WHERE t0.id_patient = ? ORDER BY t0.date_consultation DESC, t0.id DESC", idPatient);
    }
}
