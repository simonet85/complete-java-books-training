package fr.exemple.bibliotheque.livre;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

/** Chapitre 3, exercice 3 : du code exécuté une fois, au démarrage de l'application. */
@ApplicationScoped
public class OuvertureBibliotheque {

    void auDemarrage(@Observes StartupEvent evenement, CatalogueEnMemoire catalogue) {
        Log.infof("Bibliothèque ouverte : %d livres au catalogue", catalogue.tous().size());
    }
}
