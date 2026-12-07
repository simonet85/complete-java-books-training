package fr.exemple.bibliotheque.membre;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Un membre inscrit à la bibliothèque. */
@Entity
public class Membre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    // Le compte Keycloak (claim « preferred_username ») auquel ce membre est rattaché.
    @Column(nullable = false, unique = true)
    private String identifiant;

    protected Membre() { }

    public Membre(String nom, String email, String identifiant) {
        this.nom = nom;
        this.email = email;
        this.identifiant = identifiant;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getIdentifiant() { return identifiant; }
}
