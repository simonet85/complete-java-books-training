package fr.exemple.bibliotheque.exercices;

import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import fr.exemple.bibliotheque.livre.Livre;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/avis/{isbn}")
public class AvisResource {

    public record AvisDto(@Min(1) @Max(5) int note, String commentaire) { }

    @POST
    @Transactional
    public Response donner(@PathParam("isbn") String isbn, @Valid AvisDto dto) {
        Avis avis = new Avis();
        avis.livre = livre(isbn);
        avis.note = dto.note();
        avis.commentaire = dto.commentaire();
        avis.persist();
        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

    @GET
    public List<AvisDto> lister(@PathParam("isbn") String isbn) {
        List<Avis> avis = Avis.list("livre", livre(isbn));
        return avis.stream().map(a -> new AvisDto(a.note, a.commentaire)).toList();
    }

    @GET
    @Path("/moyenne")
    public Map<String, Double> moyenne(@PathParam("isbn") String isbn) {
        List<AvisDto> avis = lister(isbn);
        double moyenne = avis.stream().mapToInt(AvisDto::note).average().orElse(0);
        return Map.of("moyenne", moyenne);
    }

    private static Livre livre(String isbn) {
        return Livre.parIsbn(isbn)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
    }
}
