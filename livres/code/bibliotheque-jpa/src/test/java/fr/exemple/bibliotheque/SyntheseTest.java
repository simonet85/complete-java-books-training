package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.emprunts.Emprunt;
import fr.exemple.bibliotheque.emprunts.EmpruntImpossibleException;
import fr.exemple.bibliotheque.emprunts.ServiceEmprunt;
import fr.exemple.bibliotheque.reservations.EtatReservation;
import fr.exemple.bibliotheque.reservations.Reservation;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Chapitre 8 : les services de la bibliothèque, de bout en bout. */
class SyntheseTest extends BaseDeTest {

    @Test
    void emprunter() {
        Emprunt emprunt = emf().callInTransaction(em -> {
            Emprunt e = new ServiceEmprunt(em, HORLOGE).emprunter(6L, 1L); // Moussa, L'Étranger
            e.exemplaire().codeBarre(); // chargé tant que le contexte est ouvert
            return e;
        });

        assertEquals("ETR-001", emprunt.exemplaire().codeBarre());
        assertEquals(LocalDate.of(2026, 12, 31), emprunt.finPrevue());
    }

    @Test
    void laLimiteDeTroisEmprunts() {
        emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).emprunter(1L, 1L)); // Awa : 3e emprunt

        EmpruntImpossibleException e = assertThrows(EmpruntImpossibleException.class,
                () -> emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).emprunter(1L, 4L)));

        assertEquals("limite de 3 emprunts atteinte", e.getMessage());
    }

    @Test
    void aucunExemplaireDisponible() {
        EmpruntImpossibleException e = assertThrows(EmpruntImpossibleException.class,
                () -> emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).emprunter(6L, 2L)));

        assertEquals("aucun exemplaire disponible de Germinal", e.getMessage());
    }

    @Test
    void rendreMetLaPremiereReservationADisposition() {
        emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).rendre(12L)); // GER-001 revient

        Reservation jean = emf().callInTransaction(em -> em.find(Reservation.class, 1L));
        Reservation koffi = emf().callInTransaction(em -> em.find(Reservation.class, 2L));
        assertEquals(EtatReservation.DISPONIBLE, jean.etat());
        assertEquals(LocalDate.of(2026, 12, 17), jean.limiteRetrait());
        assertEquals(EtatReservation.EN_ATTENTE, koffi.etat()); // il reste dans la file
        JournalSql.enregistrer("ch08-rendre");
    }

    @Test
    void rendreDeuxFois() {
        EmpruntImpossibleException e = assertThrows(EmpruntImpossibleException.class,
                () -> emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).rendre(1L)));

        assertEquals("l'emprunt n° 1 est déjà rendu", e.getMessage());
    }
}
