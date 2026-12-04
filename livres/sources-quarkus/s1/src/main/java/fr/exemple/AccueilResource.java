package fr.exemple;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@Path("/accueil")
public class AccueilResource {

    @Inject
    Accueil accueil;

    @GET
    public Accueil.Visite get() {
        return accueil.accueillir();       // le record est converti en JSON automatiquement
    }
}
