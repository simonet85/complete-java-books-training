package fr.exemple.bibliotheque.membre;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

/**
 * Un membre, en style « Repository » : une entité JPA classique, qui ne sait rien de la base.
 * C'est MembreRepository qui la lit et l'enregistre.
 */
@Entity
public class Membre {

    @Id
    @GeneratedValue
    private Long id;

    private String nom;

    private String email;

    protected Membre() { }          // exigé par JPA

    public Membre(String nom, String email) {
        this.nom = nom;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
}
