package fr.exemple.resilience;

import java.time.Duration;
import java.util.List;

/** Le contrat minimal d'un bus : publier avec une clé d'événement, lire par lots. */
public interface BusEvenements extends AutoCloseable {

    record Evenement(String evenementId, String type, String payload) {}

    void publier(Evenement evenement) throws Exception;

    List<Evenement> recevoir(int maximum, Duration attente) throws Exception;
}
