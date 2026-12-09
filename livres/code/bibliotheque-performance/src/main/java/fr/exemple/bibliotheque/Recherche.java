package fr.exemple.bibliotheque;

import java.util.List;

public record Recherche(int total, List<Livre> resultats) {
}
