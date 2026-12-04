package fr.exemple.bibliotheque.emprunt;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import java.time.Clock;
import java.time.LocalDate;

/** TP 3 : une ressource qui ne crée rien elle-même, tout lui est injecté. */
@Path("/simulation")
public class SimulationResource {

    public record Simulation(LocalDate dateRetour, long joursDeRetard, double penalite) { }

    private final PolitiqueRetard politique;
    private final Clock horloge;

    SimulationResource(PolitiqueRetard politique, Clock horloge) {
        this.politique = politique;
        this.horloge = horloge;
    }

    @GET
    @Path("/{joursDeRetard}")
    public Simulation simuler(@PathParam("joursDeRetard") long joursDeRetard) {
        LocalDate dateRetour = LocalDate.now(horloge).plusDays(21);
        return new Simulation(dateRetour, joursDeRetard, politique.penalite(joursDeRetard));
    }
}
