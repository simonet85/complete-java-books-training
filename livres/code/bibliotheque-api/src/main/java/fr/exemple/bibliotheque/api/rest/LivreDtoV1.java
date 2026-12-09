package fr.exemple.bibliotheque.api.rest;

import fr.exemple.bibliotheque.api.catalogue.Livre;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LivreV1", description = "Représentation d'un livre en version 1")
public record LivreDtoV1(
        @Schema(example = "978-2-0000-0001-1") String isbn,
        String titre,
        String auteur,
        int annee) {

    public static LivreDtoV1 depuis(Livre livre) {
        return new LivreDtoV1(livre.isbn(), livre.titre(), livre.auteur(), livre.annee());
    }
}
