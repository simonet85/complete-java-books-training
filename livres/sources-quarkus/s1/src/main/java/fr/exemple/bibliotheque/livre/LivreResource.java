package fr.exemple.bibliotheque.livre;

import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.Map;

@Path("/livres")
public class LivreResource {

    @Inject
    CatalogueEnMemoire catalogue;

    @GET
    public List<LivreDto> lister(@QueryParam("genre") String genre) {           // exercice 3
        List<LivreDto> tous = catalogue.tous();
        return genre == null ? tous : tous.stream().filter(l -> genre.equals(l.genre())).toList();
    }

    @GET
    @Path("/{isbn}")
    public LivreDto trouver(@PathParam("isbn") String isbn) {
        return catalogue.trouver(isbn)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
    }

    @POST
    public Response creer(@Valid LivreDto livre) {
        if (catalogue.existe(livre.isbn())) {
            throw new RegleMetierException("un livre avec l'ISBN " + livre.isbn() + " existe déjà");
        }
        catalogue.sauver(livre);
        return Response.created(URI.create("/livres/" + livre.isbn())).entity(livre).build();
    }

    @DELETE
    @Path("/{isbn}")
    public void supprimer(@PathParam("isbn") String isbn) {
        if (!catalogue.supprimer(isbn)) {
            throw new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn);
        }
    }

    @GET
    @Path("/nombre")                                                             // exercice 1
    public Map<String, Integer> nombre() {
        return Map.of("nombre", catalogue.tous().size());
    }

    @PUT
    @Path("/{isbn}")                                                             // exercice 2
    public LivreDto modifier(@PathParam("isbn") String isbn, @Valid LivreDto livre) {
        trouver(isbn);                                  // 404 si absent
        if (!isbn.equals(livre.isbn())) {
            throw new RegleMetierException("l'ISBN ne peut pas être modifié");
        }
        catalogue.sauver(livre);
        return livre;
    }
}
