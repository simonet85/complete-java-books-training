package bibliotheque.extension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FichierTest {

    @TempDir
    Path dossier;

    @Test
    void ecrireEtRelireUnCatalogue() throws IOException {
        Path fichier = dossier.resolve("catalogue.csv");
        Files.write(fichier, List.of("111;Germinal", "222;Candide"));
        assertEquals(List.of("111;Germinal", "222;Candide"), Files.readAllLines(fichier));
        assertTrue(Files.exists(fichier));
    }

    @Test
    void leDossierEstPropreAAChaqueTest() throws IOException {
        Path fichier = dossier.resolve("catalogue.csv");
        assertTrue(Files.notExists(fichier));
        Files.createFile(fichier);
        assertTrue(Files.exists(fichier));
    }
}
