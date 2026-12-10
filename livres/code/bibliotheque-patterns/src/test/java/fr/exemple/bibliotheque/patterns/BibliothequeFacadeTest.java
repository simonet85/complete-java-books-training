package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.patterns.adaptateur.CatalogueEnMemoire;
import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.creation.FabriqueNotifications;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.evenements.BusEmprunts;
import fr.exemple.bibliotheque.patterns.evenements.JournalEvenements;
import fr.exemple.bibliotheque.patterns.evenements.NotificateurEvenements;
import fr.exemple.bibliotheque.patterns.facade.BibliothequeFacade;
import fr.exemple.bibliotheque.patterns.notification.NotificateurMemoire;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BibliothequeFacadeTest {

    private Emprunts depot;
    private JournalEvenements journal;
    private NotificateurMemoire messages;
    private BibliothequeFacade facade;

    @BeforeEach
    void preparer() {
        EmpruntBuilder.reinitialiserCompteur();
        CatalogueEnMemoire catalogue = new CatalogueEnMemoire(
                List.of(Donnees.germinal(), Donnees.candide(), Donnees.miserables()));
        depot = new Emprunts();
        BusEmprunts bus = new BusEmprunts();
        journal = new JournalEvenements();
        messages = new NotificateurMemoire();
        bus.abonner(journal);
        bus.abonner(new NotificateurEvenements(depot, new FabriqueNotifications(), messages));
        facade = new BibliothequeFacade(catalogue, depot, bus);
    }

    @Test
    void emprunterPasseParLaValidationEtPublie() {
        Emprunt emprunt = facade.emprunter(
                Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        assertEquals("E-1", emprunt.id());
        assertEquals(1, journal.lignes().size());
        assertEquals(1, messages.envois().size());
        assertEquals(1, facade.journal().taille());
    }

    @Test
    void rendrePuisAnnulerRestaureLEmprunt() {
        Emprunt emprunt = facade.emprunter(
                Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        facade.rendre(emprunt.id(), Donnees.RETOUR_EN_RETARD);
        assertEquals("RENDU", facade.emprunt(emprunt.id()).etat());
        facade.annulerDerniere();
        assertEquals("EN_COURS", facade.emprunt(emprunt.id()).etat());
        assertNull(facade.emprunt(emprunt.id()).dateRetourEffective());
    }

    @Test
    void refuseUnMembreInactifAvantDEcrire() {
        assertThrows(IllegalStateException.class, () -> facade.emprunter(
                Donnees.germinal().isbn(), Donnees.inactif(), Donnees.EMPRUNT));
        assertTrue(facade.emprunts().isEmpty());
        assertTrue(journal.lignes().isEmpty());
    }

    @Test
    void refuseUnSecondEmpruntDuMemeLivre() {
        facade.emprunter(Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        assertThrows(IllegalStateException.class, () -> facade.emprunter(
                Donnees.germinal().isbn(), Donnees.bilal(), Donnees.EMPRUNT));
        assertEquals(1, facade.emprunts().size());
    }

    @Test
    void unLivreAbsentEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> facade.emprunter(
                "0000000000000", Donnees.alice(), Donnees.EMPRUNT));
    }
}
