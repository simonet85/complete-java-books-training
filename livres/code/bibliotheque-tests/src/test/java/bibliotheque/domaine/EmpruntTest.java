package bibliotheque.domaine;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EmpruntTest {

    private static final LocalDate LUNDI = LocalDate.of(2026, 12, 7);
    private static final LocalDate FIN = LocalDate.of(2026, 12, 28);

    private static Emprunt emprunt() {
        return new Emprunt(1L, "111", 1L, LUNDI, FIN, null);
    }

    @Nested
    @DisplayName("Les invariants du record")
    class Invariants {

        @Test
        void uneFinAvantLeDebutEstRefusee() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> new Emprunt(1L, "111", 1L, LUNDI, LUNDI.minusDays(1), null));
            assertEquals("fin prévue avant le début", ex.getMessage());
        }

        @Test
        void lisbnEstObligatoire() {
            NullPointerException ex = assertThrows(NullPointerException.class,
                    () -> new Emprunt(1L, null, 1L, LUNDI, FIN, null));
            assertEquals("isbn obligatoire", ex.getMessage());
        }

        @Test
        void unEmpruntSansRetourEstEnCours() {
            Emprunt e = emprunt();
            assertAll("état de l'emprunt",
                    () -> assertTrue(e.enCours()),
                    () -> assertNull(e.retour()),
                    () -> assertEquals("111", e.isbn()),
                    () -> assertEquals(1L, e.id()));
        }
    }

    @Nested
    @DisplayName("Le calcul du retard")
    class Retards {

        @Test
        void unEmpruntEnCoursSeJugeAujourdhui() {
            assertEquals(4, emprunt().joursDeRetard(LocalDate.of(2027, 1, 1)));
        }

        @Test
        void unEmpruntRenduFigeLeRetard() {
            Emprunt rendu = emprunt().rendu(LocalDate.of(2026, 12, 30));
            assertEquals(2, rendu.joursDeRetard(LocalDate.of(2027, 3, 1)));
            assertFalse(rendu.enCours());
        }

        @Test
        void rendreNeModifiePasLOriginal() {
            Emprunt original = emprunt();
            Emprunt rendu = original.rendu(LocalDate.of(2026, 12, 30));
            assertTrue(original.enCours());
            assertFalse(rendu.enCours());
        }
    }
}
