package fr.exemple.bibliotheque.membres;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "bibliothecaire")
public class Bibliothecaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String matricule;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "personne_id", unique = true)
    private Personne personne;

    protected Bibliothecaire() {
        // exigé par JPA
    }

    public Bibliothecaire(String matricule, Personne personne) {
        this.matricule = matricule;
        this.personne = personne;
    }

    public Long id() { return id; }
    public String matricule() { return matricule; }
    public Personne personne() { return personne; }
}
