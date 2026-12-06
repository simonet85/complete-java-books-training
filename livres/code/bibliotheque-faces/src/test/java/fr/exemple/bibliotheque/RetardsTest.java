package fr.exemple.bibliotheque;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

/** Chapitre 6 : le tableau des retards, ses étiquettes et ses montants. */
@QuarkusTest
class RetardsTest extends UiTest {

    @Test
    void lesRetardsEtLesPenalites() {
        ouvrir("/retards.xhtml");

        assertThat(lignes("retards")).hasCount(3);
        assertThat(lignes("retards").nth(0)).containsText("Aminata Diallo");
        assertThat(lignes("retards").nth(0)).containsText("17 j");
        assertThat(lignes("retards").nth(0)).containsText("8,50 €");
        assertThat(lignes("retards").nth(2)).containsText("Fatou Traoré");
        assertThat(lignes("retards").nth(2)).containsText("2,00 €");
        assertThat(page.locator(".ui-datatable-footer")).containsText("Total des pénalités : 15,00 €");
        capturer("ch06-retards");
    }

    @Test
    void unRetardRenduDisparait() {
        ouvrir("/guichet.xhtml");
        choisir("guichet:membre", "Fatou Traoré (C-005)");
        lignes("guichet:emprunts").nth(0).locator("button:has-text('Rendre')").click();
        page.locator(".ui-confirm-dialog button:has-text('Oui')").click();
        assertThat(id("guichet:messages")).containsText("est rendu.");

        ouvrir("/retards.xhtml");

        assertThat(lignes("retards")).hasCount(2);
        assertThat(page.locator(".ui-datatable-footer")).containsText("Total des pénalités : 13,00 €");
    }
}
