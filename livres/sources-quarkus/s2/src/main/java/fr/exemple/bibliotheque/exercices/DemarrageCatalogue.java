package fr.exemple.bibliotheque.exercices;

import fr.exemple.bibliotheque.livre.Livre;
import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;

/** Chapitre 3, exercice 3 : du code exécuté au démarrage de l'application. */
@ApplicationScoped
public class DemarrageCatalogue {

    long livresAuDemarrage = -1;

    @Transactional                 // il faut une transaction (ou un contexte de requête) pour lire la base
    void auDemarrage(@Observes StartupEvent evenement) {
        livresAuDemarrage = Livre.count();
        Log.infof("%d livres au catalogue", livresAuDemarrage);
    }

    public long livresAuDemarrage() {
        return livresAuDemarrage;
    }
}
