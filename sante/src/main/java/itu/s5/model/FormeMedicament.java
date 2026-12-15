package itu.s5.model;

import itu.util.TableName;

@TableName("forme_medicament")
public class FormeMedicament {
    private Integer id;
    private String nom;

    public FormeMedicament(){}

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
}
