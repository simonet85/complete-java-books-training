package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** La règle des réservations, écrite avant le code. */
class ReservationTest {

    static final String ETRANGER = "9782070360024";
    static final LocalDate JOUR = LocalDate.of(2026, 12, 1);

    Bibliotheque bibliotheque;

    @BeforeEach
    void preparer() {
        bibliotheque = new Bibliotheque();
        bibliotheque.ajouter(new Livre(ETRANGER, "L'Étranger", "Albert Camus", 1));
        bibliotheque.inscrire(new Adherent("A001", "Awa"));
        bibliotheque.inscrire(new Adherent("A002", "Koffi"));
        bibliotheque.inscrire(new Adherent("A003", "Fatou"));
    }

    @Test
    void onNeReservePasUnLivreDisponible() {
        var erreur = assertThrows(EmpruntImpossibleException.class,
                () -> bibliotheque.reserver(ETRANGER, "A002"));
        assertEquals("L'Étranger est disponible : empruntez-le", erreur.getMessage());
    }

    @Test
    void lesReservationsSontServiesDansLOrdre() {
        bibliotheque.emprunter(ETRANGER, "A001", JOUR);
        bibliotheque.reserver(ETRANGER, "A003");
        bibliotheque.reserver(ETRANGER, "A002");
        assertEquals(List.of("A003", "A002"), bibliotheque.reservations(ETRANGER));
    }

    @Test
    void onNeReservePasDeuxFoisLeMemeLivre() {
        bibliotheque.emprunter(ETRANGER, "A001", JOUR);
        bibliotheque.reserver(ETRANGER, "A002");
        assertThrows(EmpruntImpossibleException.class, () -> bibliotheque.reserver(ETRANGER, "A002"));
    }

    @Test
    void leLivreRenduEstGardePourLaPremiereReservation() {
        bibliotheque.emprunter(ETRANGER, "A001", JOUR);
        bibliotheque.reserver(ETRANGER, "A002");
        bibliotheque.rendre(ETRANGER, "A001", JOUR.plusDays(5));
        var erreur = assertThrows(EmpruntImpossibleException.class,
                () -> bibliotheque.emprunter(ETRANGER, "A003", JOUR.plusDays(6)));
        assertEquals("L'Étranger est réservé pour Koffi", erreur.getMessage());
        assertDoesNotThrow(() -> bibliotheque.emprunter(ETRANGER, "A002", JOUR.plusDays(6)));
        assertEquals(List.of(), bibliotheque.reservations(ETRANGER));
    }
}
