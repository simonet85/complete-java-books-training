package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.patterns.adaptateur.CatalogueEnMemoire;
import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.evenements.BusEmprunts;
import fr.exemple.bibliotheque.patterns.evenements.EvenementEmprunt;
import fr.exemple.bibliotheque.patterns.evenements.JournalEvenements;
import fr.exemple.bibliotheque.patterns.evenements.ServiceEmprunts;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceEmpruntsTest {

    private CatalogueEnMemoire catalogue;
    private Emprunts emprunts;
    private BusEmprunts bus;
    private ServiceEmprunts service;
    private final List<EvenementEmprunt> recus = new ArrayList<>();

    @BeforeEach
    void preparer() {
        EmpruntBuilder.reinitialiserCompteur();
        catalogue = new CatalogueEnMemoire(List.of(Donnees.germinal(), Donnees.candide()));
        emprunts = new Emprunts();
        bus = new BusEmprunts();
        bus.abonner(recus::add);
        service = new ServiceEmprunts(catalogue, emprunts, bus);
    }

    @Test
    void emprunterEnregistreEtPublieUneOuverture() {
        Emprunt emprunt = service.emprunter(
                Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        assertEquals(1, emprunts.taille());
        assertEquals(1, recus.size());
        assertTrue(recus.get(0) instanceof fr.exemple.bibliotheque.patterns.evenements.EmpruntOuvert);
        assertEquals("E-1", emprunt.id());
    }

    @Test
    void rendrePublieLeRetourEtLaPenalite() {
        Emprunt emprunt = service.emprunter(
                Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        service.rendre(emprunt.id(), Donnees.RETOUR_EN_RETARD);
        var retour = (fr.exemple.bibliotheque.patterns.evenements.LivreRendu) recus.get(1);
        assertEquals("0.60", retour.penalite().toString());
        assertEquals("RENDU", emprunt.etat());
    }

    @Test
    void constaterLesRetardsPublieUnEvenementParEmprunt() {
        service.emprunter(Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        service.emprunter(Donnees.candide().isbn(), Donnees.bilal(), Donnees.EMPRUNT);
        List<Emprunt> retards = service.constaterRetards(Donnees.RETOUR_EN_RETARD);
        assertEquals(1, retards.size());
        assertEquals("E-1", retards.get(0).id());
        assertTrue(recus.get(2) instanceof fr.exemple.bibliotheque.patterns.evenements.RetardConstate);
    }

    @Test
    void journalEtNotificationSontDeuxAbonnesIndependants() {
        JournalEvenements journal = new JournalEvenements();
        bus.abonner(journal);
        Emprunt emprunt = service.emprunter(
                Donnees.germinal().isbn(), Donnees.alice(), Donnees.EMPRUNT);
        service.constaterRetards(Donnees.RETOUR_EN_RETARD);
        service.rendre(emprunt.id(), Donnees.RETOUR_EN_RETARD);
        assertEquals(3, journal.lignes().size());
        assertEquals(3, recus.size());
    }

    @Test
    void refuseUnLivreAbsent() {
        assertThrows(IllegalArgumentException.class,
                () -> service.emprunter("0000000000000", Donnees.alice(), Donnees.EMPRUNT));
    }
}
