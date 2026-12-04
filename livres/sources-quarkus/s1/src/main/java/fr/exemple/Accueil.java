package fr.exemple;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.concurrent.atomic.AtomicLong;

/** Une seule instance pour toute l'application : le compteur est partagé par toutes les requêtes. */
@ApplicationScoped
public class Accueil {

    private final AtomicLong visites = new AtomicLong();

    public Visite accueillir() {
        return new Visite("Bienvenue !", visites.incrementAndGet());
    }

    public record Visite(String message, long visites) { }
}
