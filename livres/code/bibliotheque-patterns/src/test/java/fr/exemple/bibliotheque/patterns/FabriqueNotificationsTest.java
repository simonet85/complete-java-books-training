package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.patterns.creation.CreateurNotification;
import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.creation.FabriqueNotifications;
import fr.exemple.bibliotheque.patterns.creation.Notification;
import fr.exemple.bibliotheque.patterns.creation.TypeNotification;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FabriqueNotificationsTest {

    private final FabriqueNotifications fabrique = new FabriqueNotifications();

    private Emprunt emprunt() {
        return EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-1").construire();
    }

    @Test
    void creeUneConfirmation() {
        Notification notification = fabrique.creer(
                TypeNotification.CONFIRMATION, emprunt(), Donnees.EMPRUNT);
        assertEquals("Emprunt enregistré", notification.sujet());
        assertTrue(notification.message().contains("retour prévu le 2026-11-23"));
    }

    @Test
    void creeUnRappelAvecLeNombreDeJours() {
        Emprunt emprunt = emprunt();
        emprunt.constater(Donnees.RETOUR_EN_RETARD);
        Notification notification = fabrique.creer(
                TypeNotification.RAPPEL, emprunt, Donnees.RETOUR_EN_RETARD);
        assertTrue(notification.message().contains("retard de 4 jour(s)"));
    }

    @Test
    void creeUnRetourAvecLaPenalite() {
        Emprunt emprunt = emprunt();
        emprunt.rendre(Donnees.RETOUR_EN_RETARD);
        Notification notification = fabrique.creer(
                TypeNotification.RETOUR, emprunt, Donnees.RETOUR_EN_RETARD);
        assertTrue(notification.message().contains("Pénalité : 0.60 €"));
    }

    @Test
    void unCreateurQuiNeProduitRienEstRefuse() {
        CreateurNotification vide = new CreateurNotification() {
            @Override
            protected Notification creer(Emprunt emprunt, LocalDate date) {
                return null;
            }
        };
        assertThrows(IllegalStateException.class,
                () -> vide.produire(emprunt(), Donnees.EMPRUNT));
    }
}
