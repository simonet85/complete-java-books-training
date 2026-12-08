package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.Horloge;

import java.time.LocalDate;

public final class HorlogeFixe implements Horloge {

    private final LocalDate date;

    public HorlogeFixe(LocalDate date) {
        this.date = date;
    }

    @Override
    public LocalDate aujourdhui() {
        return date;
    }
}
