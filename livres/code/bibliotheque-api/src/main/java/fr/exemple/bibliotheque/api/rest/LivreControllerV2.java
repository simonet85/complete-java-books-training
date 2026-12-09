package fr.exemple.bibliotheque.api.rest;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import fr.exemple.bibliotheque.api.catalogue.Catalogue;
import fr.exemple.bibliotheque.api.catalogue.Livre;
import fr.exemple.bibliotheque.api.catalogue.LivreIntrouvableException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/v2/livres")
@Validated
@Tag(name = "Livres v2", description = "Version 2 : genres, disponibilité et liens HAL")
public class LivreControllerV2 {

    private final Catalogue catalogue;

    public LivreControllerV2(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    @Operation(summary = "Lister les livres avec liens",
            description = "Collection HAL paginée : _links, page et _embedded.livres.")
    public PagedModel<EntityModel<LivreDtoV2>> lister(
            @RequestParam(defaultValue = "") String recherche,
            @RequestParam(defaultValue = "") String genre,
            @Parameter(description = "Numéro de page, à partir de 0")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int taille) {
        Catalogue.PageLivre resultat = catalogue.page(recherche, genre, page, taille);
        List<EntityModel<LivreDtoV2>> livres = resultat.contenu().stream()
                .map(livre -> EntityModel.of(LivreDtoV2.depuis(livre),
                        Link.of("/api/v2/livres/" + livre.isbn()).withSelfRel()))
                .toList();

        List<Link> liens = new ArrayList<>();
        liens.add(Link.of(uri(recherche, genre, page, taille)).withSelfRel());
        liens.add(Link.of(uri(recherche, genre, 0, taille)).withRel("first"));
        liens.add(Link.of(uri(recherche, genre, Math.max(resultat.pages() - 1, 0), taille)).withRel("last"));
        if (page > 0) {
            liens.add(Link.of(uri(recherche, genre, page - 1, taille)).withRel("prev"));
        }
        if (page + 1 < resultat.pages()) {
            liens.add(Link.of(uri(recherche, genre, page + 1, taille)).withRel("next"));
        }

        PagedModel.PageMetadata metadonnees = new PagedModel.PageMetadata(
                taille, page, resultat.total(), resultat.pages());
        return PagedModel.of(livres, metadonnees, liens);
    }

    @GetMapping("/{isbn}")
    @Operation(summary = "Lire un livre avec ses liens")
    public EntityModel<LivreDtoV2> lire(@PathVariable String isbn) {
        Livre livre = catalogue.parIsbn(isbn).orElseThrow(() -> new LivreIntrouvableException(isbn));
        return EntityModel.of(LivreDtoV2.depuis(livre),
                Link.of("/api/v2/livres/" + isbn).withSelfRel(),
                Link.of("/api/v2/livres?genre=" + livre.genre()).withRel("meme-genre"));
    }

    private static String uri(String recherche, String genre, int page, int taille) {
        UriComponentsBuilder base = UriComponentsBuilder.fromPath("/api/v2/livres")
                .queryParam("page", page)
                .queryParam("taille", taille);
        if (!recherche.isBlank()) {
            base.queryParam("recherche", recherche);
        }
        if (!genre.isBlank()) {
            base.queryParam("genre", genre);
        }
        return base.encode().build().toUriString();
    }
}
