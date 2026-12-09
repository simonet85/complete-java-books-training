package fr.exemple.bibliotheque.api.rest;

import fr.exemple.bibliotheque.api.catalogue.Livre;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.server.core.Relation;

@Relation(itemRelation = "livre", collectionRelation = "livres")
@Schema(name = "LivreV2", description = "Représentation d'un livre en version 2, avec genre et disponibilité")
public record LivreDtoV2(
        @Schema(example = "978-2-0000-0001-1") String isbn,
        String titre,
        String auteur,
        int annee,
        String genre,
        boolean disponible) {

    public static LivreDtoV2 depuis(Livre livre) {
        return new LivreDtoV2(livre.isbn(), livre.titre(), livre.auteur(), livre.annee(),
                livre.genre(), livre.disponible());
    }
}
