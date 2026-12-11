package itu.s5.model;

import java.util.List;

import itu.util.JoinColumn;
import itu.util.ManyToMany;
import itu.util.TableName;

@TableName("medecin")
public class Medecin {
    private Integer id;
    private String nom;
    private String prenom;

    @JoinColumn("id_specialite")
    private Specialite specialite;

    private String telephone;
    private String email;

    @ManyToMany(target = Etablissement.class, joinTable = "medecin_etablissement",
            joinColumn = "id_medecin", inverseJoinColumn = "id_etablissement")
    private List<Etablissement> etablissements;

    public Medecin() {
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

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public Specialite getSpecialite() {
        return specialite;
    }

    public void setSpecialite(Specialite specialite) {
        this.specialite = specialite;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Etablissement> getEtablissements() {
        return etablissements;
    }

    public void setEtablissements(List<Etablissement> etablissements) {
        this.etablissements = etablissements;
    }
}
