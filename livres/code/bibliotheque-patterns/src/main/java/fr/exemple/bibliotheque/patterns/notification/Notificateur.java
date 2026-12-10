package fr.exemple.bibliotheque.patterns.notification;

/** Le canal d'envoi minimal : tout décorateur implémente la même opération. */
public interface Notificateur {

    void envoyer(String destinataire, String sujet, String message);
}
