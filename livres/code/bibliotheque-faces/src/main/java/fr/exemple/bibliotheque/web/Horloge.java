package fr.exemple.bibliotheque.web;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/** L'horloge de la bibliothèque : la date de bibliotheque.aujourdhui, comme dans les tomes SQL et JPA. */
@ApplicationScoped
public class Horloge {

    @ConfigProperty(name = "bibliotheque.aujourdhui")
    LocalDate aujourdhui;

    @Produces
    @ApplicationScoped
    Clock horloge() {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(aujourdhui.atStartOfDay(zone).toInstant(), zone);
    }
}
