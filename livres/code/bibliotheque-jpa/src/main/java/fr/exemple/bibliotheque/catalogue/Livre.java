package fr.exemple.bibliotheque.catalogue;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** La fiche du catalogue (une « description » au sens du tome UML). */
@Entity
@Table(name = "livre")
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 13)
    private Isbn isbn; // converti par IsbnConverter

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(nullable = false, length = 100)
    private String auteur;

    @Column(length = 30)
    private String genre;

    private Integer annee;

    @Version // verrouillage optimiste (chapitre 6)
    private int version;

    // Composition : le livre crée et possède ses exemplaires.
    @OneToMany(mappedBy = "livre", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("codeBarre")
    private List<Exemplaire> exemplaires = new ArrayList<>();

    protected Livre() {
        // exigé par JPA
    }

    public Livre(Isbn isbn, String titre, String auteur, String genre, Integer annee) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.genre = genre;
        this.annee = annee;
    }

    public Exemplaire ajouterExemplaire(String codeBarre) {
        Exemplaire exemplaire = new Exemplaire(this, codeBarre);
        exemplaires.add(exemplaire);
        return exemplaire;
    }

    public void retirerExemplaire(Exemplaire exemplaire) {
        exemplaires.remove(exemplaire);
    }

    public Long id() { return id; }
    public Isbn isbn() { return isbn; }
    public String titre() { return titre; }
    public String auteur() { return auteur; }
    public String genre() { return genre; }
    public Integer annee() { return annee; }
    public int version() { return version; }
    public List<Exemplaire> exemplaires() { return Collections.unmodifiableList(exemplaires); }

    public void changerTitre(String titre) {
        this.titre = titre;
    }
}
