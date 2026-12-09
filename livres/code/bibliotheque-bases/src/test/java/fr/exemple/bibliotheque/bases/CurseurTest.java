package fr.exemple.bibliotheque.bases;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CurseurTest {

    @Test
    void encoder_puis_decoder_rend_la_meme_position() {
        Curseur curseur = new Curseur(LocalDateTime.of(2026, 1, 3, 2, 0, 0), "9780000180000");
        assertEquals(curseur, Curseur.decoder(curseur.encoder()));
        assertEquals("2026-01-03T02:00:00|9780000180000", curseur.encoder());
    }

    @Test
    void un_curseur_sans_barre_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> Curseur.decoder("2026-01-03T02:00:00"));
    }

    @Test
    void un_isbn_invalide_dans_le_curseur_est_refuse() {
        assertThrows(IllegalArgumentException.class,
                () -> Curseur.decoder("2026-01-03T02:00:00|abc"));
    }

    @Test
    void un_curseur_vide_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> Curseur.decoder("  "));
    }
}
