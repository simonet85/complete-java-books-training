package fr.exemple.bibliotheque.api.graphql;

import java.util.List;

public record PageLivres(List<LivreGraphql> contenu, int page, int taille, int total, int pages) {
}
