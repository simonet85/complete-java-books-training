package fr.exemple.bibliotheque.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Le bean de la page d'accueil : « #{accueil.…} » dans index.xhtml. */
@Named
@RequestScoped
public class Accueil {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    @Inject
    EntityManager em;

    @Inject
    Clock horloge;

    public String getAujourdhui() {
        return LocalDate.now(horloge).format(FORMAT);
    }

    public long getNombreDeLivres() {
        return em.createQuery("select count(l) from Livre l", Long.class).getSingleResult();
    }

    public long getEmpruntsEnCours() {
        return em.createQuery("select count(e) from Emprunt e where e.retour is null", Long.class)
                 .getSingleResult();
    }
}
