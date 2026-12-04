package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import fr.exemple.bibliotheque.emprunt.Emprunt;
import fr.exemple.bibliotheque.emprunt.JournalEmprunts;
import fr.exemple.bibliotheque.emprunt.PolitiqueRetard;
import fr.exemple.bibliotheque.emprunt.ServiceEmprunt;
import fr.exemple.bibliotheque.livre.Livre;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ServiceEmpruntTest {

    @Inject                     // dans un test Quarkus, on peut injecter n'importe quel bean
    ServiceEmprunt service;

    @Inject
    JournalEmprunts journal;

    @Inject
    PolitiqueRetard politique;  // on demande l'interface, CDI fournit PolitiqueStandard

    void ajouterLivre(String isbn) {
        // Un @Transactional ici serait ignoré : appel interne, il ne passe pas par le proxy CDI.
        QuarkusTransaction.requiringNew().run(() -> {
            Livre l = new Livre();
            l.isbn = isbn;
            l.titre = "Livre " + isbn;
            l.auteur = "Test";
            l.annee = 2000;
            l.persist();
        });
    }

    @Test
    void unEmpruntPublieUnEvenement() {
        ajouterLivre("2000000000001");
        long avant = journal.total();
        Emprunt e = service.emprunter("2000000000001", 2L);
        assertEquals(avant + 1, journal.total());
        assertEquals(ServiceEmprunt.DUREE_JOURS, e.getFinPrevue().toEpochDay() - e.getDebut().toEpochDay());
    }

    @Test
    void unIsbnInconnuLeveUneException() {
        assertThrows(RessourceIntrouvableException.class, () -> service.emprunter("0000000000000", 1L));
    }

    @Test
    void laPolitiqueStandardCoute50CentimesParJour() {
        assertEquals(2.0, politique.penalite(4));
    }
}
