package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.catalogue.Isbn;
import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import fr.exemple.bibliotheque.reservations.EtatReservation;
import fr.exemple.bibliotheque.reservations.Reservation;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Chapitre 1 : entités et attributs. */
class EntitesTest extends BaseDeTest {

    @Test
    void persisterUnLivre() {
        Livre lion = new Livre(new Isbn("9782070612758"), "Le Lion", "Joseph Kessel", "roman", 1958);

        emf().runInTransaction(em -> {
            em.persist(lion);
            // IDENTITY : la base attribue la clé, Hibernate fait l'INSERT tout de suite pour la connaître
            assertNotNull(lion.id());
        });

        assertEquals(100L, lion.id()); // START WITH 100 dans schema.sql
        JournalSql.enregistrer("ch01-persist");
    }

    @Test
    void lIsbnEstConvertiDansLesDeuxSens() {
        Livre livre = emf().callInTransaction(em -> em.find(Livre.class, 1L));

        assertEquals(new Isbn("9782070360024"), livre.isbn());
    }

    @Test
    void unIsbnInvalideEstRefuseCoteJava() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Isbn("978207"));

        assertEquals("ISBN invalide : 978207", e.getMessage());
    }

    @Test
    void lesDatesSontDesLocalDate() {
        Membre awa = emf().callInTransaction(em -> em.find(Membre.class, 1L));

        assertEquals(LocalDate.of(2025, 1, 15), awa.adhesion());
    }

    @Test
    void lEtatDUneReservationEstLuEnToutesLettres() {
        Reservation r = emf().callInTransaction(em -> em.find(Reservation.class, 5L));

        assertEquals(EtatReservation.DISPONIBLE, r.etat());
    }

    /** Piège : en mode validate, « length = 30 » ne vérifie rien ; c'est Oracle qui refuse. */
    @Test
    void lengthNeProtegeRien() {
        Livre livre = new Livre(new Isbn("9782070612758"), "Le Lion", "Joseph Kessel", "x".repeat(31), 1958);

        RuntimeException e = assertThrows(RuntimeException.class,
                () -> emf().runInTransaction(em -> em.persist(livre)));

        assertTrue(racine(e).getMessage().startsWith("ORA-12899"), racine(e).getMessage());
    }

    /** Même chose pour « unique = true » : la contrainte livre_isbn_uk du tome SQL fait le travail. */
    @Test
    void uniqueNeProtegeRien() {
        Livre doublon = new Livre(new Isbn("9782253004226"), "Germinal (poche)", "Émile Zola", "roman", 1885);

        RuntimeException e = assertThrows(RuntimeException.class,
                () -> emf().runInTransaction(em -> em.persist(doublon)));

        assertTrue(racine(e).getMessage().startsWith("ORA-00001"), racine(e).getMessage());
        assertTrue(racine(e).getMessage().contains("LIVRE_ISBN_UK"), racine(e).getMessage());
    }
}
