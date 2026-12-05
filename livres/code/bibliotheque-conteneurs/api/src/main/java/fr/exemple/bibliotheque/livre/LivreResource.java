package fr.exemple.bibliotheque.livre;

import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import jakarta.transaction.Transactional;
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

@Path("/livres")
public class LivreResource {

    @GET
    public List<LivreDto> lister(@QueryParam("auteur") String auteur) {
        List<Livre> livres = (auteur == null) ? Livre.listAll() : Livre.parAuteur(auteur);
        return livres.stream().map(LivreDto::depuis).toList();
    }

    @GET
    @Path("/{isbn}")
    public LivreDto trouver(@PathParam("isbn") String isbn) {
        return LivreDto.depuis(charger(isbn));
    }

    @POST
    @Transactional
    public Response creer(@Valid LivreDto dto) {
        if (Livre.parIsbn(dto.isbn()).isPresent()) {
            throw new RegleMetierException("un livre avec l'ISBN " + dto.isbn() + " existe déjà");
        }
        Livre livre = new Livre();
        dto.copierDans(livre);
        livre.persist();
        return Response.created(URI.create("/livres/" + livre.isbn)).entity(LivreDto.depuis(livre)).build();
    }

    @PUT
    @Path("/{isbn}")
    @Transactional
    public LivreDto modifier(@PathParam("isbn") String isbn, @Valid LivreDto dto) {
        Livre livre = charger(isbn);
        dto.copierDans(livre);          // entité « gérée » : modifiée en base à la fin de la transaction
        return LivreDto.depuis(livre);
    }

    @DELETE
    @Path("/{isbn}")
    @Transactional
    public void supprimer(@PathParam("isbn") String isbn) {
        charger(isbn).delete();         // méthode void : réponse 204 No Content
    }

    private static Livre charger(String isbn) {
        return Livre.parIsbn(isbn)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
    }
}
