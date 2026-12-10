package fr.exemple.bibliotheque.qualite.avant;

public class LivreAvant {

    public String isbn;
    public String titre;
    public String auteur;
    public int annee;

    public LivreAvant(String isbn, String titre, String auteur, int annee) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.annee = annee;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof LivreAvant)) {
            return false;
        }
        LivreAvant livre = (LivreAvant) autre;
        return isbn.equals(livre.isbn);
    }

    public String resume() {
        return titre + " (" + annee + ")";
    }
}
