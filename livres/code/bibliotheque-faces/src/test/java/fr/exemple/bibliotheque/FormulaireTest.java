package fr.exemple.bibliotheque;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

/** Chapitre 3 : le formulaire « Nouveau livre », sa validation et son convertisseur d'ISBN. */
@QuarkusTest
class FormulaireTest extends UiTest {

    @Test
    void lesChampsObligatoires() {
        ouvrir("/nouveau-livre.xhtml");

        id("livre:ajouter").click();

        assertThat(id("livre:messages")).containsText("L'ISBN est obligatoire.");
        assertThat(id("livre:messages")).containsText("Le titre est obligatoire.");
        assertThat(id("livre:messages")).containsText("L'auteur est obligatoire.");
        capturer("ch03-obligatoires");
    }

    @Test
    void unIsbnInvalide() {
        ouvrir("/nouveau-livre.xhtml");
        id("livre:isbn").fill("978-2-07-061275-8");
        id("livre:titre").fill("Le Lion");
        id("livre:auteur").fill("Joseph Kessel");

        id("livre:ajouter").click();

        assertThat(id("livre:messages")).containsText("ISBN invalide");
        assertThat(id("livre:messages")).containsText("Un ISBN compte 13 chiffres, sans tirets.");
        capturer("ch03-isbn-invalide");
    }

    @Test
    void unIsbnDejaPris() {
        ouvrir("/nouveau-livre.xhtml");
        id("livre:isbn").fill("9782253004226");             // celui de Germinal
        id("livre:titre").fill("Germinal (poche)");
        id("livre:auteur").fill("Émile Zola");

        id("livre:ajouter").click();

        assertThat(id("livre:messages")).containsText("Cet ISBN existe déjà");
    }

    @Test
    void ajouterUnLivre() {
        ouvrir("/nouveau-livre.xhtml");
        id("livre:isbn").fill("9782070612758");
        id("livre:titre").fill("Le Lion");
        id("livre:auteur").fill("Joseph Kessel");
        id("livre:annee_input").fill("1958");
        capturer("ch03-formulaire");

        id("livre:ajouter").click();

        assertThat(page).hasURL(SITE + "/catalogue.xhtml");
        assertThat(id("messagesGlobaux")).containsText("« Le Lion » ajouté au catalogue.");
        assertThat(page.locator(".ui-paginator-current").first()).hasText("page 1 sur 3");
        page.locator("th:has-text('Titre') input").pressSequentially("Lion");
        assertThat(lignes("catalogue:livres")).hasCount(1);
        assertThat(lignes("catalogue:livres").first()).containsText("Joseph Kessel");
        capturer("ch03-ajoute");
    }
}
