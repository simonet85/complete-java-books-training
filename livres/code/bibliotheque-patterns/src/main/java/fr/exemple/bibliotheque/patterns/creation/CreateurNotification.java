package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Le créateur : la méthode {@code produire} fixe le contrôle commun,
 * la méthode fabrique {@code creer} choisit la classe concrète.
 */
public abstract class CreateurNotification {

    public final Notification produire(Emprunt emprunt, LocalDate date) {
        Objects.requireNonNull(emprunt, "emprunt");
        Objects.requireNonNull(date, "date");
        Notification notification = creer(emprunt, date);
        if (notification == null) {
            throw new IllegalStateException("le créateur n'a rien produit");
        }
        return notification;
    }

    protected abstract Notification creer(Emprunt emprunt, LocalDate date);
}
