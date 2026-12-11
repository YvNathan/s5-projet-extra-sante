package itu.s5.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import itu.util.Column;
import itu.util.JoinColumn;
import itu.util.OneToMany;
import itu.util.TableName;

@TableName("ordonnance")
public class Ordonnance {
    private Integer id;

    @JoinColumn("id_consultation")
    private Consultation consultation;

    @Column("date_ordonnance")
    private Timestamp dateOrdonnance;

    private String remarque;

    @OneToMany(target = LigneOrdonnance.class, mappedBy = "id_ordonnance")
    private List<LigneOrdonnance> lignes = new ArrayList<>();

    public Ordonnance() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Consultation getConsultation() {
        return consultation;
    }

    public void setConsultation(Consultation consultation) {
        this.consultation = consultation;
    }

    public Timestamp getDateOrdonnance() {
        return dateOrdonnance;
    }

    public void setDateOrdonnance(Timestamp dateOrdonnance) {
        this.dateOrdonnance = dateOrdonnance;
    }

    public String getRemarque() {
        return remarque;
    }

    public void setRemarque(String remarque) {
        this.remarque = remarque;
    }

    public List<LigneOrdonnance> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneOrdonnance> lignes) {
        this.lignes = lignes;
    }
}
