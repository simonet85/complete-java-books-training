package fr.exemple.bibliotheque.emprunt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Chaque jour à l'heure dite (bibliotheque.rappels-cron), les rappels de retard partent seuls. */
@Component
public class RappelsPlanifies {

    private static final Logger LOG = LoggerFactory.getLogger(RappelsPlanifies.class);

    private final ServiceEmprunt service;

    RappelsPlanifies(ServiceEmprunt service) {
        this.service = service;
    }

    // secondes minutes heures jour-du-mois mois jour-de-la-semaine : « 0 0 8 * * * » = chaque jour à 8 h
    @Scheduled(cron = "${bibliotheque.rappels-cron}")
    void envoyer() {
        LOG.info("rappels planifiés : {} retard(s)", service.publierRappels());
    }
}
