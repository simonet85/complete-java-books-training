package fr.exemple.bibliotheque.qualite.propre;

import java.time.LocalDate;
import java.util.Optional;

/** Façade de la bibliotheque : compose catalogue et regles, sans les exposer. */
public final class GestionBibliotheque {

    private final Catalogue catalogue = new Catalogue();
    private final ReglesPret regles = new ReglesPret();
    private final RapportTexte rapport = new RapportTexte();

    public void ajouter(Livre livre) {
        catalogue.ajouter(livre);
    }

    public Emprunt emprunter(Isbn isbn, String membre, LocalDate debut) {
        Livre livre = catalogue.trouver(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Livre absent : " + isbn));
        return regles.preparer(livre.isbn(), membre, livre.categorie(), debut);
    }

    public int taille() {
        return catalogue.taille();
    }

    public Optional<Livre> trouver(Isbn isbn) {
        return catalogue.trouver(isbn);
    }

    public String rapport() {
        return rapport.produire(catalogue);
    }
}
