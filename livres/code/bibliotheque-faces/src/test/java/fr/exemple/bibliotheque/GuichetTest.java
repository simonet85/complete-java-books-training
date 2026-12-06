package fr.exemple.bibliotheque;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

/** Chapitres 4 et 5 : le guichet, en AJAX, avec une boîte de confirmation. */
@QuarkusTest
class GuichetTest extends UiTest {

    @Test
    void choisirUnMembreAfficheSesEmprunts() {
        ouvrir("/guichet.xhtml");

        choisir("guichet:membre", "Awa Koné (C-001)");     // AJAX : seul le tableau est redessiné

        assertThat(lignes("guichet:emprunts")).hasCount(2);
        assertThat(lignes("guichet:emprunts").nth(0)).containsText("Germinal");
        assertThat(lignes("guichet:emprunts").nth(0)).containsText("en retard");
        assertThat(lignes("guichet:emprunts").nth(1)).containsText("L'Enfant noir");
        capturer("ch04-membre");
    }

    @Test
    void emprunterPuisAtteindreLaLimite() {
        ouvrir("/guichet.xhtml");
        choisir("guichet:membre", "Awa Koné (C-001)");
        assertThat(lignes("guichet:emprunts")).hasCount(2);

        choisir("guichet:livre", "L'Étranger");
        id("guichet:emprunter").click();

        assertThat(id("guichet:messages")).containsText(
                "Emprunt n° 100 : L'Étranger (ETR-001), à rendre le 31/12/2026.");
        assertThat(lignes("guichet:emprunts")).hasCount(3);
        capturer("ch04-emprunt");

        choisir("guichet:livre", "La Peste");
        id("guichet:emprunter").click();

        assertThat(id("guichet:messages")).containsText("Emprunt refusé : limite de 3 emprunts atteinte.");
        assertThat(lignes("guichet:emprunts")).hasCount(3);
        capturer("ch04-refus");
    }

    @Test
    void rendreAvecConfirmation() throws SQLException {
        ouvrir("/guichet.xhtml");
        choisir("guichet:membre", "Awa Koné (C-001)");
        assertThat(lignes("guichet:emprunts")).hasCount(2);

        lignes("guichet:emprunts").nth(0).locator("button:has-text('Rendre')").click();

        assertThat(page.locator(".ui-confirm-dialog")).isVisible();
        assertThat(page.locator(".ui-confirm-dialog")).containsText("Enregistrer le retour de « Germinal » ?");
        capturer("ch05-confirmation");

        page.locator(".ui-confirm-dialog button:has-text('Oui')").click();

        assertThat(id("guichet:messages")).containsText("Germinal (GER-002) est rendu.");
        assertThat(lignes("guichet:emprunts")).hasCount(1);
        capturer("ch05-rendu");
        // la règle des réservations du tome JPA a suivi : Jean Kouassi peut venir chercher Germinal
        assertEquals("DISPONIBLE", valeur("SELECT etat FROM reservation WHERE id = 1"));
    }
}
