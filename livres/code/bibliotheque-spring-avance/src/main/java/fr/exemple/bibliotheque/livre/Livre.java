package fr.exemple.bibliotheque.livre;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import fr.exemple.bibliotheque.commun.RegleMetierException;

@Entity
@Table(name = "livre")
public class Livre {

    @Id
    private String isbn;
    private String titre;
    private String auteur;
    private int exemplaires;
    private int disponibles;

    protected Livre() {
    }

    public Livre(String isbn, String titre, String auteur, int exemplaires) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.exemplaires = exemplaires;
        this.disponibles = exemplaires;
    }

    public void emprunterUn() {
        if (disponibles <= 0) {
            throw new RegleMetierException("INDISPONIBLE",
                    "Le livre " + isbn + " n'a plus d'exemplaire disponible");
        }
        disponibles--;
    }

    public void rendreUn() {
        if (disponibles >= exemplaires) {
            throw new RegleMetierException("DEJA_RENDU",
                    "Tous les exemplaires de " + isbn + " sont déjà au catalogue");
        }
        disponibles++;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitre() {
        return titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public int getExemplaires() {
        return exemplaires;
    }

    public int getDisponibles() {
        return disponibles;
    }
}
