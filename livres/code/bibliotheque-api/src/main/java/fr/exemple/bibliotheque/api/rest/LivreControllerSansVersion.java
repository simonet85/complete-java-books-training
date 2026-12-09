package fr.exemple.bibliotheque.api.rest;

import java.util.List;
import java.util.Locale;

import fr.exemple.bibliotheque.api.catalogue.Catalogue;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/livres")
@Validated
@Tag(name = "Livres sans numéro", description = "Version choisie par en-tête ou par type de média")
public class LivreControllerSansVersion {

    static final String V1 = "application/vnd.bibliotheque.v1+json";
    static final String V2 = "application/vnd.bibliotheque.v2+json";
    static final String SUCCESSEUR = "</api/v2/livres>; rel=\"successor-version\"";
    static final String COUCHER = "Wed, 31 Dec 2027 23:59:59 GMT";

    private final Catalogue catalogue;

    public LivreControllerSansVersion(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, V1, V2})
    @Operation(summary = "Lister les livres, version négociée",
            description = "X-API-Version: 1 ou 2, ou Accept: application/vnd.bibliotheque.vN+json. "
                    + "La version 1 est dépréciée et annonce son successeur.")
    @Parameter(name = "X-API-Version", description = "1 ou 2 ; absent, la version 1 s'applique")
    public ResponseEntity<?> lister(
            @RequestHeader(value = "X-API-Version", required = false) String versionEntete,
            @RequestHeader(value = HttpHeaders.ACCEPT, required = false) String accept,
            @RequestParam(defaultValue = "") String recherche,
            @RequestParam(defaultValue = "") String genre,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int taille) {

        int version = choisirVersion(versionEntete, accept);
        MediaType demande = typeDemande(accept);
        Catalogue.PageLivre resultat = catalogue.page(recherche, genre, page, taille);

        if (version == 2) {
            List<LivreDtoV2> corps = resultat.contenu().stream().map(LivreDtoV2::depuis).toList();
            return ResponseEntity.ok().contentType(demande).header("X-API-Version", "2").body(corps);
        }
        List<LivreDtoV1> corps = resultat.contenu().stream().map(LivreDtoV1::depuis).toList();
        return ResponseEntity.ok()
                .contentType(demande)
                .header("X-API-Version", "1")
                .header("Deprecation", "true")
                .header("Sunset", COUCHER)
                .header("Link", SUCCESSEUR)
                .body(corps);
    }

    static int choisirVersion(String entete, String accept) {
        Integer parEntete = lireEntete(entete);
        Integer parAccept = lireAccept(accept);
        if (parEntete != null && parAccept != null && !parEntete.equals(parAccept)) {
            throw new IllegalArgumentException(
                    "X-API-Version=" + parEntete + " contredit Accept=" + accept);
        }
        if (parEntete != null) {
            return parEntete;
        }
        return parAccept != null ? parAccept : 1;
    }

    private static Integer lireEntete(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        int version = Integer.parseInt(valeur.strip());
        if (version != 1 && version != 2) {
            throw new IllegalArgumentException("Version demandée inconnue : " + version);
        }
        return version;
    }

    private static Integer lireAccept(String accept) {
        if (accept == null) {
            return null;
        }
        String valeur = accept.toLowerCase(Locale.ROOT);
        if (valeur.contains(V1)) {
            return 1;
        }
        if (valeur.contains(V2)) {
            return 2;
        }
        return null;
    }

    private static MediaType typeDemande(String accept) {
        if (accept != null) {
            String valeur = accept.toLowerCase(Locale.ROOT);
            if (valeur.contains(V2)) {
                return MediaType.parseMediaType(V2);
            }
            if (valeur.contains(V1)) {
                return MediaType.parseMediaType(V1);
            }
        }
        return MediaType.APPLICATION_JSON;
    }
}
