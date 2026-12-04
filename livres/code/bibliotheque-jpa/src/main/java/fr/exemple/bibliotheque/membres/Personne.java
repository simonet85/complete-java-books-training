package fr.exemple.bibliotheque.membres;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "personne")
public class Personne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    protected Personne() {
        // exigé par JPA
    }

    public Personne(String nom, String email) {
        this.nom = nom;
        this.email = email;
    }

    public Long id() { return id; }
    public String nom() { return nom; }
    public String email() { return email; }
}
