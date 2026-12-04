package fr.exemple.bibliotheque.catalogue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Archétype « description » (bleu) : la fiche du catalogue, valable pour tous les exemplaires.
 * Composition : un exemplaire n'existe que rattaché à son livre, qui seul peut le créer.
 */
public class Livre {

    private final String isbn;
    private final String titre;
    private final String auteur;
    private final int annee;
    private final List<Exemplaire> exemplaires = new ArrayList<>();

    public Livre(String isbn, String titre, String auteur, int annee) {
        this.isbn = Objects.requireNonNull(isbn);
        this.titre = Objects.requireNonNull(titre);
        this.auteur = Objects.requireNonNull(auteur);
        this.annee = annee;
    }

    public Exemplaire ajouterExemplaire(String codeBarre) {
        Exemplaire exemplaire = new Exemplaire(codeBarre, this);
        exemplaires.add(exemplaire);
        return exemplaire;
    }

    public List<Exemplaire> exemplaires() {
        return Collections.unmodifiableList(exemplaires);
    }

    public String isbn() {
        return isbn;
    }

    public String titre() {
        return titre;
    }

    public String auteur() {
        return auteur;
    }

    public int annee() {
        return annee;
    }
}
