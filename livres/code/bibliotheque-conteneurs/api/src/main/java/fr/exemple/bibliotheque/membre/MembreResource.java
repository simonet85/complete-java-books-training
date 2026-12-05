package fr.exemple.bibliotheque.membre;

import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/membres")
public class MembreResource {

    private final MembreRepository membres;

    MembreResource(MembreRepository membres) {      // injection par constructeur : pas besoin de @Inject
        this.membres = membres;
    }

    @GET
    public List<MembreDto> lister() {
        return membres.listAll().stream().map(MembreDto::depuis).toList();
    }

    @GET
    @Path("/{id}")
    public MembreDto trouver(@PathParam("id") Long id) {
        return membres.findByIdOptional(id)
                .map(MembreDto::depuis)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun membre n° " + id));
    }

    @POST
    @Transactional
    public Response inscrire(@Valid MembreDto dto) {
        if (membres.parEmail(dto.email()).isPresent()) {
            throw new RegleMetierException("email déjà utilisé : " + dto.email());
        }
        Membre membre = new Membre(dto.nom(), dto.email());
        membres.persist(membre);
        return Response.created(URI.create("/membres/" + membre.getId())).entity(MembreDto.depuis(membre)).build();
    }
}
