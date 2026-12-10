package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.patterns.adaptateur.CatalogueEnMemoire;
import fr.exemple.bibliotheque.patterns.commandes.CommandeEmprunter;
import fr.exemple.bibliotheque.patterns.commandes.CommandeRendre;
import fr.exemple.bibliotheque.patterns.commandes.JournalCommandes;
import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.evenements.BusEmprunts;
import fr.exemple.bibliotheque.patterns.evenements.ServiceEmprunts;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommandeTest {

    private CatalogueEnMemoire catalogue;
    private Emprunts emprunts;
    private ServiceEmprunts service;
    private JournalCommandes journal;

    @BeforeEach
    void preparer() {
        EmpruntBuilder.reinitialiserCompteur();
        catalogue = new CatalogueEnMemoire(
                List.of(Donnees.germinal(), Donnees.candide(), Donnees.miserables()));
        emprunts = new Emprunts();
        service = new ServiceEmprunts(catalogue, emprunts, new BusEmprunts());
        journal = new JournalCommandes();
    }

    @Test
    void annulerUnEmpruntLeRetire() {
        CommandeEmprunter commande = new CommandeEmprunter(
                service, Donnees.germinal(), Donnees.alice(), Donnees.EMPRUNT);
        journal.executer(commande);
        assertEquals(1, emprunts.taille());
        String id = commande.id();
        journal.annulerDerniere();
        assertEquals(0, emprunts.taille());
        assertThrows(IllegalArgumentException.class, () -> emprunts.exiger(id));
    }

    @Test
    void annulerUnRetourRestaureLEtatPrecedent() {
        CommandeEmprunter emprunter = new CommandeEmprunter(
                service, Donnees.germinal(), Donnees.alice(), Donnees.EMPRUNT);
        journal.executer(emprunter);
        journal.executer(new CommandeRendre(service, emprunter.id(), Donnees.RETOUR_EN_RETARD));
        assertEquals("RENDU", emprunts.exiger(emprunter.id()).etat());
        journal.annulerDerniere();
        assertEquals("EN_COURS", emprunts.exiger(emprunter.id()).etat());
        assertNull(emprunts.exiger(emprunter.id()).dateRetourEffective());
        assertTrue(emprunts.estEmprunte(Donnees.germinal().isbn()));
    }

    @Test
    void leJournalEmpileDansLOrdre() {
        journal.executer(new CommandeEmprunter(
                service, Donnees.germinal(), Donnees.alice(), Donnees.EMPRUNT));
        journal.executer(new CommandeEmprunter(
                service, Donnees.candide(), Donnees.alice(), Donnees.EMPRUNT));
        assertEquals(2, journal.taille());
        assertTrue(journal.descriptions().get(0).contains("Candide"));
    }

    @Test
    void annulerSansCommandeEchoue() {
        assertThrows(IllegalStateException.class, journal::annulerDerniere);
    }

    @Test
    void uneCommandeNeSExecutePasDeuxFois() {
        CommandeEmprunter commande = new CommandeEmprunter(
                service, Donnees.germinal(), Donnees.alice(), Donnees.EMPRUNT);
        commande.executer();
        assertThrows(IllegalStateException.class, commande::executer);
        assertFalse(emprunts.tous().isEmpty());
    }
}
