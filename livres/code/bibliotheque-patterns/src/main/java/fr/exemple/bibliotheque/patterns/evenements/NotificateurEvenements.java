package fr.exemple.bibliotheque.patterns.evenements;

import fr.exemple.bibliotheque.patterns.creation.FabriqueNotifications;
import fr.exemple.bibliotheque.patterns.creation.Notification;
import fr.exemple.bibliotheque.patterns.creation.TypeNotification;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.notification.Notificateur;
import java.time.LocalDate;

/** Un abonné qui traduit les événements en messages, sans connaître l'émetteur. */
public final class NotificateurEvenements implements EcouteurEmprunt {

    private final Emprunts emprunts;
    private final FabriqueNotifications fabrique;
    private final Notificateur notificateur;

    public NotificateurEvenements(Emprunts emprunts, FabriqueNotifications fabrique,
                                  Notificateur notificateur) {
        this.emprunts = emprunts;
        this.fabrique = fabrique;
        this.notificateur = notificateur;
    }

    @Override
    public void recevoir(EvenementEmprunt evenement) {
        if (evenement instanceof EmpruntOuvert e) {
            envoyer(TypeNotification.CONFIRMATION, e.idEmprunt(), e.date());
        } else if (evenement instanceof RetardConstate e) {
            envoyer(TypeNotification.RAPPEL, e.idEmprunt(), e.date());
        } else if (evenement instanceof LivreRendu e) {
            envoyer(TypeNotification.RETOUR, e.idEmprunt(), e.date());
        }
    }

    private void envoyer(TypeNotification type, String idEmprunt, LocalDate date) {
        Emprunt emprunt = emprunts.exiger(idEmprunt);
        Notification notification = fabrique.creer(type, emprunt, date);
        notificateur.envoyer(emprunt.membre().nom(), notification.sujet(), notification.message());
    }
}
