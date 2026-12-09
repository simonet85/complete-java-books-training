package fr.exemple.bibliotheque.livre;

import java.io.Serializable;

public record LivreVue(String isbn, String titre, String auteur, int exemplaires, int disponibles)
        implements Serializable {
}
