package fr.exemple.bibliotheque;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

/** Chapitre 1 : la page d'accueil, un bean et des expressions #{…}. */
@QuarkusTest
class AccueilTest extends UiTest {

    @Test
    void laPageDAccueilLitLaBase() {
        ouvrir("/index.xhtml");

        assertThat(page.locator(".ui-panel-content")).containsText("Nous sommes le jeudi 10 décembre 2026.");
        assertThat(page.locator(".ui-panel-content")).containsText("Le catalogue compte 12 livres");
        assertThat(page.locator(".ui-panel-content")).containsText("8 emprunts sont en cours");
        capturer("ch01-accueil");
    }
}
