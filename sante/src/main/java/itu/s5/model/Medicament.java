package itu.s5.model;

import itu.util.JoinColumn;
import itu.util.TableName;

@TableName("medicament")
public class Medicament {
    private Integer id;
    private String nom;

    @JoinColumn("id_forme")
    private FormeMedicament forme;
    private String dosage;

    public Medicament() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public FormeMedicament getForme() {
        return forme;
    }

    public void setForme(FormeMedicament forme) {
        this.forme = forme;
    }
}
