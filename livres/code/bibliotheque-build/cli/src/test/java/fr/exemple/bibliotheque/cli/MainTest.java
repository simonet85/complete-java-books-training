package fr.exemple.bibliotheque.cli;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void afficheLeParcoursComplet() {
        ByteArrayOutputStream tampon = new ByteArrayOutputStream();
        PrintStream sortie = new PrintStream(tampon, true, StandardCharsets.UTF_8);

        Main.afficher(sortie);

        String texte = tampon.toString(StandardCharsets.UTF_8);
        assertTrue(texte.contains("Bibliotheque version 1.0.0"));
        assertTrue(texte.contains("Catalogue : 3 livres"));
        assertTrue(texte.contains("Bilan : 3 emprunts, 2 en retard, 1.50 EUR de penalites"));
    }
}
