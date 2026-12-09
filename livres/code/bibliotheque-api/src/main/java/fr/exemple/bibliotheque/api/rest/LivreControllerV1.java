package fr.exemple.bibliotheque.api.rest;

import java.net.URI;
import java.util.List;

import fr.exemple.bibliotheque.api.catalogue.Catalogue;
import fr.exemple.bibliotheque.api.catalogue.Livre;
import fr.exemple.bibliotheque.api.catalogue.LivreIntrouvableException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/livres")
@Validated
@Tag(name = "Livres v1", description = "Version 1 de l'API, figée")
public class LivreControllerV1 {

    private final Catalogue catalogue;

    public LivreControllerV1(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    @Operation(summary = "Lister les livres", description = "Liste filtrée, sans métadonnées de pagination.")
    public List<LivreDtoV1> lister(
            @RequestParam(defaultValue = "") String recherche,
            @RequestParam(defaultValue = "") String genre,
            @Parameter(description = "Numéro de page, à partir de 0")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int taille) {
        return catalogue.page(recherche, genre, page, taille).contenu().stream()
                .map(LivreDtoV1::depuis)
                .toList();
    }

    @GetMapping("/{isbn}")
    @Operation(summary = "Lire un livre par ISBN")
    @ApiResponse(responseCode = "200", description = "Le livre")
    @ApiResponse(responseCode = "404", description = "ISBN inconnu",
            content = @Content(schema = @Schema(implementation = org.springframework.http.ProblemDetail.class)))
    public LivreDtoV1 lire(@PathVariable String isbn) {
        Livre livre = catalogue.parIsbn(isbn).orElseThrow(() -> new LivreIntrouvableException(isbn));
        return LivreDtoV1.depuis(livre);
    }

    @PostMapping
    @Operation(summary = "Ajouter un livre",
            description = "Crée un livre. La réponse porte l'en-tête Location.")
    @ApiResponse(responseCode = "201", description = "Livre créé",
            headers = @Header(name = "Location", description = "URI du livre créé"))
    @ApiResponse(responseCode = "400", description = "Corps invalide")
    @ApiResponse(responseCode = "409", description = "ISBN déjà présent")
    public ResponseEntity<LivreDtoV1> ajouter(@Valid @RequestBody NouveauLivre nouveau) {
        Livre livre = catalogue.ajouter(new Livre(nouveau.isbn(), nouveau.titre(),
                nouveau.auteur(), nouveau.annee(), nouveau.genre(), true));
        URI lieu = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{isbn}").buildAndExpand(livre.isbn()).toUri();
        return ResponseEntity.created(lieu).body(LivreDtoV1.depuis(livre));
    }
}
