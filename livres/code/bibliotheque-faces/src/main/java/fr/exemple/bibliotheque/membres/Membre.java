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
import java.time.LocalDate;

/** Un rôle joué par une personne (tome UML, chapitre 7). */
@Entity
@Table(name = "membre")
public class Membre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_carte", nullable = false, unique = true, length = 10)
    private String numeroCarte;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "personne_id", unique = true)
    private Personne personne;

    @Column(nullable = false)
    private LocalDate adhesion;

    protected Membre() {
        // exigé par JPA
    }

    public Membre(String numeroCarte, Personne personne, LocalDate adhesion) {
        this.numeroCarte = numeroCarte;
        this.personne = personne;
        this.adhesion = adhesion;
    }

    public Long id() { return id; }
    public String numeroCarte() { return numeroCarte; }
    public Personne personne() { return personne; }
    public LocalDate adhesion() { return adhesion; }
}
