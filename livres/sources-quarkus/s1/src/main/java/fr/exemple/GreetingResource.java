package fr.exemple;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@Path("/hello")
public class GreetingResource {

    @ConfigProperty(name = "bibliotheque.accueil")   // lu dans application.properties
    String accueil;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return accueil;
    }

    @GET
    @Path("/{nom}")
    @Produces(MediaType.TEXT_PLAIN)
    public String bonjour(@PathParam("nom") String nom) {
        return "Bonjour " + nom + " !";
    }
}
