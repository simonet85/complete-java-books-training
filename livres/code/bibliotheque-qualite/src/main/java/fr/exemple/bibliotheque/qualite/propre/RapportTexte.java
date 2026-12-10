package fr.exemple.bibliotheque.qualite.propre;

import java.util.Locale;

/** Rend un catalogue sous forme de texte ; aucune dependance a la console. */
public class RapportTexte {

    public static final int ANNEE_MIN_ETIQUETTE = 1900;

    public String produire(Catalogue catalogue) {
        StringBuilder texte = new StringBuilder("Catalogue (")
                .append(catalogue.taille())
                .append(" livres)\n");
        for (Livre livre : catalogue.tous()) {
            texte.append("- ").append(livre.resume()).append('\n');
        }
        return texte.toString();
    }

    /** Une etiquette par livre recent, dans un format unique. */
    public String etiquettes(Catalogue catalogue) {
        StringBuilder texte = new StringBuilder();
        for (Livre livre : catalogue.tous()) {
            if (livre.annee() > ANNEE_MIN_ETIQUETTE) {
                texte.append(livre.titre().toUpperCase(Locale.ROOT))
                        .append(" / ")
                        .append(livre.auteur())
                        .append(" / ")
                        .append(livre.annee())
                        .append('\n');
            }
        }
        return texte.toString();
    }
}
