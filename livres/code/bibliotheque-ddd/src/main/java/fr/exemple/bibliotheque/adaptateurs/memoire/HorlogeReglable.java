package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.Horloge;

import java.time.LocalDate;

/** Horloge réglable pour les démonstrations et les tests de retard. */
public final class HorlogeReglable implements Horloge {

    private LocalDate date;

    public HorlogeReglable(LocalDate date) {
        this.date = date;
    }

    public void regler(LocalDate date) {
        this.date = date;
    }

    @Override
    public LocalDate aujourdhui() {
        return date;
    }
}
