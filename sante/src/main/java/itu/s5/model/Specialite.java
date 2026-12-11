package itu.s5.model;

import itu.util.TableName;

@TableName("specialite")
public class Specialite {
    private Integer id;
    private String libelle;

    public Specialite() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }
}
