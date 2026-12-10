package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;

public final class CreateurRetour extends CreateurNotification {

    @Override
    protected Notification creer(Emprunt emprunt, LocalDate date) {
        return new RetourEnregistre(emprunt);
    }
}
