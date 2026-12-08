package fr.exemple.bibliotheque.livre;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Un livre du catalogue : une entité JPA ordinaire, sans rien de propre à Spring. */
@Entity
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // colonne identité de la base : 1, 2, 3...
    private Long id;

    @Column(unique = true, nullable = false, length = 13)
    private String isbn;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(nullable = false)
    private String auteur;

    private String genre;

    private int annee;

    protected Livre() { }               // exigé par JPA

    public Livre(String isbn, String titre, String auteur, String genre, int annee) {
        modifier(isbn, titre, auteur, genre, annee);
    }

    public void modifier(String isbn, String titre, String auteur, String genre, int annee) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.genre = genre;
        this.annee = annee;
    }

    public Long getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitre() { return titre; }
    public String getAuteur() { return auteur; }
    public String getGenre() { return genre; }
    public int getAnnee() { return annee; }
}
