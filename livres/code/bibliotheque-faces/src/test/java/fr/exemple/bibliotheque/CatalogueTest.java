package fr.exemple.bibliotheque;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

/** Chapitre 2 : le tableau du catalogue (pagination, tri, filtre) et la fiche d'un livre. */
@QuarkusTest
class CatalogueTest extends UiTest {

    @Test
    void cinqLivresParPage() {
        ouvrir("/catalogue.xhtml");

        assertThat(lignes("catalogue:livres")).hasCount(5);
        assertThat(lignes("catalogue:livres").first()).containsText("Cahier d'un retour au pays natal");
        assertThat(page.locator(".ui-paginator-current").first()).hasText("page 1 sur 3");
        capturer("ch02-catalogue");
    }

    @Test
    void trierParAnnee() {
        ouvrir("/catalogue.xhtml");

        page.locator("th:has-text('Année')").click();      // un clic sur l'en-tête : tri croissant

        assertThat(lignes("catalogue:livres").first()).containsText("Candide");
        assertThat(lignes("catalogue:livres").first()).containsText("1759");
    }

    @Test
    void filtrerParAuteur() {
        ouvrir("/catalogue.xhtml");

        page.locator("th:has-text('Auteur') input").pressSequentially("Camus");

        assertThat(lignes("catalogue:livres")).hasCount(2);
        // tri linguistique français d'Oracle (langue de la JVM) : l'apostrophe est ignorée,
        // « LaPeste » passe avant « LEtranger »
        assertThat(lignes("catalogue:livres").nth(0)).containsText("La Peste");
        assertThat(lignes("catalogue:livres").nth(1)).containsText("L'Étranger");
        capturer("ch02-filtre");
    }

    @Test
    void laFicheDeGerminal() {
        ouvrir("/catalogue.xhtml");
        page.locator("th:has-text('Titre') input").pressSequentially("Germinal");
        page.locator("a:has-text('Germinal')").click();     // le lien h:link vers livre.xhtml?id=2

        assertThat(page).hasURL(SITE + "/livre.xhtml?id=2");
        assertThat(lignes("exemplaires")).hasCount(3);
        assertThat(lignes("exemplaires").nth(0)).containsText("GER-001");
        assertThat(lignes("exemplaires").nth(0)).containsText("sorti");
        assertThat(lignes("exemplaires").nth(0)).containsText("22/12/2026");
        capturer("ch02-fiche");
    }
}
