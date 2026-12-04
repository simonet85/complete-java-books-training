package fr.exemple.bibliotheque.commun;

import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/** Transforme nos exceptions métier en réponses HTTP lisibles. */
public class TraducteurErreurs {

    @ServerExceptionMapper
    public Response introuvable(RessourceIntrouvableException e) {
        return Response.status(Response.Status.NOT_FOUND).entity(new Erreur(e.getMessage())).build();
    }

    @ServerExceptionMapper
    public Response regleViolee(RegleMetierException e) {
        return Response.status(Response.Status.CONFLICT).entity(new Erreur(e.getMessage())).build();
    }
}
