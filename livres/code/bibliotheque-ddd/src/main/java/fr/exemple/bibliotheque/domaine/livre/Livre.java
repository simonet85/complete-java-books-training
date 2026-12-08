package fr.exemple.bibliotheque.domaine.livre;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;

public final class Livre {

    private final Isbn isbn;
    private final String titre;
    private final String auteur;
    private final String genre;
    private final int exemplaires;

    public Livre(Isbn isbn, String titre, String auteur, String genre, int exemplaires) {
        if (titre == null || titre.isBlank()) {
            throw new RegleMetierException("TITRE_INVALIDE", "titre obligatoire");
        }
        if (auteur == null || auteur.isBlank()) {
            throw new RegleMetierException("AUTEUR_INVALIDE", "auteur obligatoire");
        }
        if (exemplaires < 1) {
            throw new RegleMetierException("EXEMPLAIRES_INVALIDES",
                    "un livre doit avoir au moins un exemplaire");
        }
        this.isbn = isbn;
        this.titre = titre.strip();
        this.auteur = auteur.strip();
        this.genre = genre == null || genre.isBlank() ? "non classé" : genre.strip();
        this.exemplaires = exemplaires;
    }

    public Isbn isbn() {
        return isbn;
    }

    public String titre() {
        return titre;
    }

    public String auteur() {
        return auteur;
    }

    public String genre() {
        return genre;
    }

    public int exemplaires() {
        return exemplaires;
    }

    public boolean possedeExemplaire(int numero) {
        return numero >= 1 && numero <= exemplaires;
    }
}
