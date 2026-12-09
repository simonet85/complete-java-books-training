package fr.exemple.bibliotheque.bases;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenerateurTest {

    @Test
    void les_memes_graines_donnent_les_memes_livres() {
        List<Livre> a = Generateur.livres(500);
        List<Livre> b = Generateur.livres(500);
        assertEquals(a, b);
    }

    @Test
    void les_isbn_sont_uniques_et_font_treize_chiffres() {
        List<Livre> livres = Generateur.livres(5_000);
        Set<String> vus = new HashSet<>();
        for (Livre livre : livres) {
            assertEquals(13, livre.isbn().length(), livre.isbn());
            assertTrue(livre.isbn().matches("\\d{13}"), livre.isbn());
            assertTrue(vus.add(livre.isbn()), "doublon " + livre.isbn());
        }
    }

    @Test
    void les_genres_viennent_du_catalogue() {
        Set<String> genres = Set.of(Generateur.GENRES);
        for (Livre livre : Generateur.livres(1_000)) {
            assertTrue(genres.contains(livre.genre()), livre.genre());
        }
    }

    @Test
    void le_livre_temoin_est_reproductible() {
        Livre temoin = Generateur.livres(100).stream()
                .filter(l -> l.isbn().equals("9780000000042"))
                .findFirst()
                .orElseThrow();
        assertEquals("La mer au bout de la nuit", temoin.titre());
    }

    @Test
    void les_emprunts_couvrent_les_quatre_annees() {
        List<Emprunt> emprunts = Generateur.emprunts(48_000);
        Set<Integer> annees = new HashSet<>();
        for (Emprunt e : emprunts) {
            assertTrue(!e.dateEmprunt().isBefore(LocalDate.of(2023, 1, 1)));
            assertTrue(e.dateEmprunt().isBefore(LocalDate.of(2027, 1, 1)));
            annees.add(e.dateEmprunt().getYear());
        }
        assertEquals(Set.of(2023, 2024, 2025, 2026), annees);
    }
}
