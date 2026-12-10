package fr.exemple.bibliotheque.patterns.notification;

import java.time.LocalDate;

/** Décorateur : date le sujet, puis délègue au canal suivant. */
public final class NotificateurHorodate implements Notificateur {

    private final Notificateur suivant;
    private final LocalDate date;

    public NotificateurHorodate(Notificateur suivant, LocalDate date) {
        this.suivant = suivant;
        this.date = date;
    }

    @Override
    public void envoyer(String destinataire, String sujet, String message) {
        suivant.envoyer(destinataire, "[" + date + "] " + sujet, message);
    }
}
