package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.patterns.notification.Notificateur;
import fr.exemple.bibliotheque.patterns.notification.NotificateurAudit;
import fr.exemple.bibliotheque.patterns.notification.NotificateurHorodate;
import fr.exemple.bibliotheque.patterns.notification.NotificateurMemoire;
import org.junit.jupiter.api.Test;

class NotificateurTest {

    @Test
    void leCanalMemoireConserveLesEnvois() {
        NotificateurMemoire memoire = new NotificateurMemoire();
        memoire.envoyer("Alice", "Sujet", "Message");
        assertEquals("Alice | Sujet | Message", memoire.envois().get(0));
    }

    @Test
    void lHorodatageModifieLeSujetEtPasLeMessage() {
        NotificateurMemoire memoire = new NotificateurMemoire();
        Notificateur notificateur = new NotificateurHorodate(memoire, Donnees.EMPRUNT);
        notificateur.envoyer("Alice", "Sujet", "Message");
        assertEquals("Alice | [2026-11-02] Sujet | Message", memoire.envois().get(0));
    }

    @Test
    void lAuditVoitLeSujetAvantOuApresLHorodatage() {
        NotificateurMemoire memoire = new NotificateurMemoire();
        NotificateurAudit audit = new NotificateurAudit(
                new NotificateurHorodate(memoire, Donnees.EMPRUNT));
        audit.envoyer("Alice", "Sujet", "Message");
        assertEquals("Alice | Sujet", audit.journal().get(0));
        assertTrue(memoire.envois().get(0).contains("[2026-11-02] Sujet"));
    }

    @Test
    void lesDecorateursSeComposentDansLOrdre() {
        NotificateurMemoire memoire = new NotificateurMemoire();
        Notificateur auditExterne = new NotificateurAudit(
                new NotificateurHorodate(memoire, Donnees.RETOUR_EN_RETARD));
        auditExterne.envoyer("Bilal", "Retour", "Merci");
        assertEquals("Bilal | [2026-11-27] Retour | Merci", memoire.envois().get(0));
    }
}
