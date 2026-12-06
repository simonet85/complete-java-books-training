package fr.exemple.assistant.catalogue;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Un test ordinaire : pas de Spring, pas de Claude. */
class CatalogueTest {

    private final Catalogue catalogue = new Catalogue();

    @Test
    void la_recherche_par_auteur_ignore_majuscules_et_accents() {
        assertThat(catalogue.parAuteur("hugo")).extracting(Livre::titre)
                .containsExactly("Les Misérables", "Notre-Dame de Paris");
        assertThat(catalogue.parAuteur("SAINT-EXUPERY")).extracting(Livre::titre)
                .containsExactly("Le Petit Prince");
    }

    @Test
    void la_recherche_par_genre() {
        assertThat(catalogue.parGenre("Récit")).extracting(Livre::titre).containsExactly("L'Enfant noir");
    }
}
