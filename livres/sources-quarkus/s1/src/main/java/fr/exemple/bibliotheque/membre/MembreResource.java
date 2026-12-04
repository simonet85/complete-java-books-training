package fr.exemple.bibliotheque.membre;

import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

/** Mini-projet 2 : les membres, en mémoire. */
@Path("/membres")
public class MembreResource {

    private final RegistreMembres registre;

    MembreResource(RegistreMembres registre) {
        this.registre = registre;
    }

    @GET
    public List<Membre> lister() {
        return registre.tous();
    }

    @GET
    @Path("/{id}")
    public Membre trouver(@PathParam("id") long id) {
        return registre.trouver(id)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun membre n° " + id));
    }

    @POST
    public Response inscrire(@Valid NouveauMembre nouveau) {
        Membre m = registre.inscrire(nouveau.nom(), nouveau.email());
        return Response.created(URI.create("/membres/" + m.id())).entity(m).build();
    }
}
