package fr.exemple.bibliotheque.patterns.notification;

public final class NotificateurConsole implements Notificateur {

    @Override
    public void envoyer(String destinataire, String sujet, String message) {
        System.out.println(destinataire + " — " + sujet + " : " + message);
    }
}
