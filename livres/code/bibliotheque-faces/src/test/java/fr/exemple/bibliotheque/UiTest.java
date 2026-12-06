package fr.exemple.bibliotheque;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/**
 * Base des tests d'interface : la base est remise dans l'état des tomes SQL et JPA avant chaque
 * test, puis Playwright pilote le navigateur Edge installé sur le poste, comme un utilisateur.
 */
public abstract class UiTest {

    static final String URL_BASE = "jdbc:oracle:thin:@//localhost:1522/XEPDB1";
    static final String SITE = "http://localhost:8089";   // quarkus.http.test-port

    private static Playwright playwright;
    private static Browser navigateur;
    private BrowserContext contexte;
    protected Page page;

    @BeforeAll
    static void lancerLeNavigateur() {
        playwright = Playwright.create();
        navigateur = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("msedge"));
    }

    @AfterAll
    static void fermerLeNavigateur() {
        navigateur.close();
        playwright.close();
    }

    @BeforeEach
    void preparer() throws SQLException {
        remettreLaBaseAZero();
        contexte = navigateur.newContext(new Browser.NewContextOptions()
                .setViewportSize(1100, 640).setLocale("fr-FR"));
        page = contexte.newPage();
    }

    @AfterEach
    void fermerLaPage() {
        contexte.close();
    }

    protected void ouvrir(String chemin) {
        page.navigate(SITE + chemin);
    }

    /** Un élément Faces par son identifiant complet, qui contient des « : » (guichet:membre). */
    protected Locator id(String idFaces) {
        return page.locator("[id='" + idFaces + "']");
    }

    /** Choisit une valeur dans un p:selectOneMenu : ouvrir la liste, cliquer l'option. */
    protected void choisir(String idMenu, String libelle) {
        id(idMenu).click();
        // guillemets doubles : un libellé peut contenir une apostrophe (« L'Étranger »)
        page.locator("[id='" + idMenu + "_panel'] li[data-label=\"" + libelle + "\"]").click();
    }

    /** Les lignes d'un p:dataTable (hors ligne « aucun résultat »). */
    protected Locator lignes(String idTableau) {
        return page.locator("[id='" + idTableau + "_data'] tr:not(.ui-datatable-empty-message)");
    }

    /** Capture d'écran pour le livre, dans sorties/. */
    protected void capturer(String nom) {
        page.screenshot(new Page.ScreenshotOptions().setPath(Path.of("sorties", nom + ".png")));
    }

    /** Lit une valeur directement dans Oracle, pour vérifier ce que l'écran ne montre pas. */
    protected static String valeur(String requete) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL_BASE, "biblio", "biblio");
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(requete)) {
            r.next();
            return r.getString(1);
        }
    }

    private static void remettreLaBaseAZero() throws SQLException {
        try (Connection c = DriverManager.getConnection(URL_BASE, "biblio", "biblio");
             Statement s = c.createStatement()) {
            s.execute("""
                    BEGIN
                      FOR o IN (SELECT object_name, object_type FROM user_objects
                                WHERE object_type IN ('VIEW', 'PROCEDURE', 'FUNCTION', 'SEQUENCE')
                                  AND object_name NOT LIKE 'ISEQ$$%') LOOP
                        EXECUTE IMMEDIATE 'DROP ' || o.object_type || ' ' || o.object_name;
                      END LOOP;
                      FOR t IN (SELECT table_name FROM user_tables) LOOP
                        EXECUTE IMMEDIATE 'DROP TABLE ' || t.table_name || ' CASCADE CONSTRAINTS PURGE';
                      END LOOP;
                    END;""");
            for (String script : List.of("schema.sql", "donnees.sql", "ajouts-jpa.sql")) {
                for (String instruction : instructions(script)) {
                    s.execute(instruction);
                }
            }
        }
    }

    /** Découpe un script SQL*Plus simple : une instruction par « ; » en fin de ligne. */
    private static List<String> instructions(String ressource) {
        List<String> resultat = new ArrayList<>();
        StringBuilder courante = new StringBuilder();
        for (String ligne : lire(ressource).split("\\R")) {
            String l = ligne.strip();
            if (l.isEmpty() || l.startsWith("--") || l.toUpperCase().startsWith("SET ")) {
                continue;
            }
            courante.append(ligne).append('\n');
            if (l.endsWith(";")) {
                String instruction = courante.toString().strip();
                resultat.add(instruction.substring(0, instruction.length() - 1));
                courante.setLength(0);
            }
        }
        return resultat;
    }

    private static String lire(String ressource) {
        try (InputStream in = UiTest.class.getClassLoader().getResourceAsStream(ressource)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
