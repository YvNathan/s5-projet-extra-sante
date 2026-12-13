package itu.s5.model;

import itu.util.Column;
import itu.util.JoinColumn;
import itu.util.TableName;

@TableName("ligne_ordonnance")
public class LigneOrdonnance {
    private Integer id;

    @JoinColumn("id_ordonnance")
    private Ordonnance ordonnance;

    @JoinColumn("id_medicament")
    private Medicament medicament;

    private String posologie;

    @Column("duree_jours")
    private Integer dureeJours;

    private Integer quantite;
    private String instructions;

    public LigneOrdonnance() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Ordonnance getOrdonnance() {
        return ordonnance;
    }

    public void setOrdonnance(Ordonnance ordonnance) {
        this.ordonnance = ordonnance;
    }

    public Medicament getMedicament() {
        return medicament;
    }

    public void setMedicament(Medicament medicament) {
        this.medicament = medicament;
    }

    public String getPosologie() {
        return posologie;
    }

    public void setPosologie(String posologie) {
        this.posologie = posologie;
    }

    public Integer getDureeJours() {
        return dureeJours;
    }

    public void setDureeJours(Integer dureeJours) {
        this.dureeJours = dureeJours;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
}
