package fr.exemple.bibliotheque.patterns.notification;

import java.util.ArrayList;
import java.util.List;

/** Décorateur : conserve une trace de chaque envoi sans changer le canal. */
public final class NotificateurAudit implements Notificateur {

    private final Notificateur suivant;
    private final List<String> journal = new ArrayList<>();

    public NotificateurAudit(Notificateur suivant) {
        this.suivant = suivant;
    }

    @Override
    public void envoyer(String destinataire, String sujet, String message) {
        journal.add(destinataire + " | " + sujet);
        suivant.envoyer(destinataire, sujet, message);
    }

    public List<String> journal() {
        return List.copyOf(journal);
    }
}
