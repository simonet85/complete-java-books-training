package fr.exemple.bibliotheque.emprunt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.exemple.bibliotheque.commun.BibliothequeProprietes;
import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.livre.LivreRepository;
import fr.exemple.bibliotheque.membre.Membre;
import fr.exemple.bibliotheque.membre.MembreRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.observation.ObservationRegistry;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Le service, sans Spring ni base : des doublures, un vrai registre de métriques. */
class ServiceEmpruntTest {

    private final EmpruntRepository emprunts = mock(EmpruntRepository.class);
    private final LivreRepository livres = mock(LivreRepository.class);
    private final MembreRepository membres = mock(MembreRepository.class);
    private final SimpleMeterRegistry metres = new SimpleMeterRegistry();

    private final Livre livre = new Livre("9782070360024", "L'Étranger", "Albert Camus", "roman", 1942);
    private final Membre membre = new Membre("Awa Koné", "awa@exemple.fr");

    private ServiceEmprunt service;

    @BeforeEach
    void preparer() {
        BibliothequeProprietes proprietes =
                new BibliothequeProprietes(21, 3, new BigDecimal("0.50"), "standard", null, 0);
        Clock horloge = Clock.fixed(
                LocalDate.of(2026, 12, 7).atStartOfDay(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        service = new ServiceEmprunt(emprunts, livres, membres, new PolitiqueStandard(proprietes),
                proprietes, horloge, metres, ObservationRegistry.create());
        when(livres.findByIsbn(livre.getIsbn())).thenReturn(Optional.of(livre));
        when(membres.findById(1L)).thenReturn(Optional.of(membre));
        when(emprunts.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void un_emprunt_accepte_est_compte() {
        service.emprunter(livre.getIsbn(), 1L);

        Counter acceptes = metres.counter("bibliotheque.emprunts", "resultat", "accepte");
        assertThat(acceptes.count()).isEqualTo(1.0);
    }

    @Test
    void un_emprunt_refuse_est_compte_meme_s_il_leve() {
        when(emprunts.existsByLivreIdAndRetourIsNull(any())).thenReturn(true);

        assertThatThrownBy(() -> service.emprunter(livre.getIsbn(), 1L))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("déjà emprunté");

        Counter refuses = metres.counter("bibliotheque.emprunts", "resultat", "refuse");
        assertThat(refuses.count()).isEqualTo(1.0);
    }
}
