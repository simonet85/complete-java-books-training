package fr.exemple.bibliotheque.emprunt;

import static org.assertj.core.api.Assertions.assertThat;

import fr.exemple.bibliotheque.TestcontainersConfiguration;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

/**
 * Une tranche JPA : entités et repositories seulement, sur un vrai Oracle (Testcontainers),
 * avec les données de data.sql. Chaque test est annulé (rollback) à la fin.
 */
@DataJpaTest
@Import(TestcontainersConfiguration.class)
class EmpruntRepositoryTest {

    @Autowired
    EmpruntRepository emprunts;

    @Test
    void germinal_est_emprunte_par_koffi() {
        assertThat(emprunts.existsByLivreIdAndRetourIsNull(2L)).isTrue();   // Germinal
        assertThat(emprunts.existsByLivreIdAndRetourIsNull(1L)).isFalse();  // L'Étranger
        assertThat(emprunts.countByMembreIdAndRetourIsNull(2L)).isEqualTo(1);
    }

    @Test
    void en_retard_selon_la_date() {
        assertThat(emprunts.enRetard(LocalDate.of(2026, 11, 23))).isEmpty();      // dernier jour : à l'heure
        assertThat(emprunts.enRetard(LocalDate.of(2026, 11, 24)))
                .extracting(e -> e.getLivre().getTitre())
                .containsExactly("Germinal");
    }
}
