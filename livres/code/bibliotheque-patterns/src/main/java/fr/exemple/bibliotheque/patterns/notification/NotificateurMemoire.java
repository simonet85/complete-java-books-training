package fr.exemple.bibliotheque.patterns.notification;

import java.util.ArrayList;
import java.util.List;

/** Un canal de test ou de démonstration : il garde les envois en mémoire. */
public final class NotificateurMemoire implements Notificateur {

    private final List<String> envois = new ArrayList<>();

    @Override
    public void envoyer(String destinataire, String sujet, String message) {
        envois.add(destinataire + " | " + sujet + " | " + message);
    }

    public List<String> envois() {
        return List.copyOf(envois);
    }
}
