package fr.exemple.bibliotheque.emprunt;

import static org.assertj.core.api.Assertions.assertThat;

import fr.exemple.bibliotheque.commun.BibliothequeProprietes;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Un test unitaire : pas de Spring, pas de base. On fabrique les objets soi-même. */
class PolitiqueRetardTest {

    private final BibliothequeProprietes proprietes =
            new BibliothequeProprietes(21, 3, new BigDecimal("0.50"), "standard", null);

    @Test
    void standard_chaque_jour_compte() {
        PolitiqueRetard politique = new PolitiqueStandard(proprietes);
        assertThat(politique.penalite(0)).isEqualByComparingTo("0");
        assertThat(politique.penalite(5)).isEqualByComparingTo("2.50");
    }

    @Test
    void clemente_trois_jours_offerts() {
        PolitiqueRetard politique = new PolitiqueClemente(proprietes);
        assertThat(politique.penalite(2)).isEqualByComparingTo("0");
        assertThat(politique.penalite(5)).isEqualByComparingTo("1.00");
    }
}
