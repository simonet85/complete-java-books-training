package fr.exemple.bibliotheque.membre;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import fr.exemple.bibliotheque.commun.RegleMetierException;

@Entity
@Table(name = "membre")
public class Membre {

    @Id
    private String id;
    private String nom;
    private String email;
    @Enumerated(EnumType.STRING)
    private Formule formule;
    private boolean actif;

    protected Membre() {
    }

    public Membre(String id, String nom, String email, Formule formule, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.formule = formule;
        this.actif = actif;
    }

    public void verifierActif() {
        if (!actif) {
            throw new RegleMetierException("ADHERENT_INACTIF", "L'adhérent " + id + " est désactivé");
        }
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public Formule getFormule() {
        return formule;
    }

    public boolean isActif() {
        return actif;
    }
}
