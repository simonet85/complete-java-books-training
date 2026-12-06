package fr.exemple.assistant.recommandation;

import java.util.List;

/** La réponse attendue de Claude, en JSON : Spring AI la convertit en objets Java. */
public record Conseil(List<Recommandation> livres) {

    public record Recommandation(String isbn, String titre, String raison) { }
}
