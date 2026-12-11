package itu.s5.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

import itu.util.Column;
import itu.util.JoinColumn;
import itu.util.OneToMany;
import itu.util.TableName;

@TableName("consultation")
public class Consultation {
    private Integer id;

    @JoinColumn("id_patient")
    private Patient patient;

    @JoinColumn("id_medecin")
    private Medecin medecin;

    @JoinColumn("id_etablissement")
    private Etablissement etablissement;

    @Column("date_consultation")
    private Date dateConsultation;

    private String motif;

    private BigDecimal temperature;

    @Column("tension_systolique")
    private Integer tensionSystolique;

    @Column("tension_diastolique")
    private Integer tensionDiastolique;

    private Integer pulsation;
    private BigDecimal poids;

    @OneToMany(target = Ordonnance.class, mappedBy = "id_consultation")
    private List<Ordonnance> ordonnances;

    public Consultation() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Medecin getMedecin() {
        return medecin;
    }

    public void setMedecin(Medecin medecin) {
        this.medecin = medecin;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public Date getDateConsultation() {
        return dateConsultation;
    }

    public void setDateConsultation(Date dateConsultation) {
        this.dateConsultation = dateConsultation;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public Integer getTensionSystolique() {
        return tensionSystolique;
    }

    public void setTensionSystolique(Integer tensionSystolique) {
        this.tensionSystolique = tensionSystolique;
    }

    public Integer getTensionDiastolique() {
        return tensionDiastolique;
    }

    public void setTensionDiastolique(Integer tensionDiastolique) {
        this.tensionDiastolique = tensionDiastolique;
    }

    public Integer getPulsation() {
        return pulsation;
    }

    public void setPulsation(Integer pulsation) {
        this.pulsation = pulsation;
    }

    public BigDecimal getPoids() {
        return poids;
    }

    public void setPoids(BigDecimal poids) {
        this.poids = poids;
    }

    public List<Ordonnance> getOrdonnances() {
        return ordonnances;
    }

    public void setOrdonnances(List<Ordonnance> ordonnances) {
        this.ordonnances = ordonnances;
    }
}
