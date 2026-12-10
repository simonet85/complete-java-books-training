package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;

public final class CreateurRappel extends CreateurNotification {

    @Override
    protected Notification creer(Emprunt emprunt, LocalDate date) {
        return new RappelRetard(emprunt, date);
    }
}
