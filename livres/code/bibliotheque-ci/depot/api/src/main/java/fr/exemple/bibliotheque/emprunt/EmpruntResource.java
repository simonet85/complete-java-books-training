package fr.exemple.bibliotheque.emprunt;

import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/emprunts")
public class EmpruntResource {

    private final ServiceEmprunt service;

    EmpruntResource(ServiceEmprunt service) {
        this.service = service;
    }

    @POST
    public Response emprunter(@Valid DemandeEmprunt demande) {
        Emprunt e = service.emprunter(demande.isbn(), demande.idMembre());
        return Response.status(Response.Status.CREATED).entity(EmpruntDto.depuis(e)).build();
    }

    @POST
    @Path("/{id}/retour")
    public EmpruntDto rendre(@PathParam("id") Long id) {
        return EmpruntDto.depuis(service.rendre(id));
    }

    @GET
    @Path("/en-retard")
    public List<EmpruntDto> enRetard() {
        return service.enRetard().stream().map(EmpruntDto::depuis).toList();
    }

    @GET
    @Path("/penalites/{idMembre}")
    public Map<String, Object> penalites(@PathParam("idMembre") Long idMembre) {
        return Map.of("idMembre", idMembre, "montant", service.penalites(idMembre));
    }
}
