package fr.exemple.bibliotheque.k8s;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CatalogueTest {

    @Test
    void contientCinqLivres() {
        assertEquals(5, Catalogue.LIVRES.size());
    }

    @Test
    void produitUnTableauJson() {
        String json = Catalogue.json();
        assertTrue(json.startsWith("[{"));
        assertTrue(json.endsWith("}]"));
        assertTrue(json.contains("9780000000042"));
        assertTrue(json.contains("La mer au bout de la nuit"));
    }

    @Test
    void exporteUnFichierLisible(@TempDir Path dossier) throws Exception {
        Path fichier = Path.of(Catalogue.exporter(dossier));
        String contenu = Files.readString(fichier);
        assertTrue(contenu.contains("\"livres\":["));
        assertTrue(contenu.contains("\"source\":\"bibliotheque-k8s\""));
    }
}
