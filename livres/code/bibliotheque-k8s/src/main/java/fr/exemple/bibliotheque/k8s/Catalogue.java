package fr.exemple.bibliotheque.k8s;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/** Le catalogue de démonstration : cinq livres, assez pour voir un service répondre. */
public final class Catalogue {

    public record Livre(String isbn, String titre, String auteur, int annee) {
        public String json() {
            return Json.objet("isbn", Json.chaine(isbn),
                    "titre", Json.chaine(titre),
                    "auteur", Json.chaine(auteur),
                    "annee", Integer.toString(annee));
        }
    }

    public static final List<Livre> LIVRES = List.of(
            new Livre("9780000000042", "La mer au bout de la nuit", "Awa Diallo", 2018),
            new Livre("9780000000003", "Les saisons du baobab", "Koffi Mensah", 2021),
            new Livre("9780000000006", "Une histoire de lignes", "Claire Roux", 2019),
            new Livre("9780000000010", "Le silence des machines", "Linus Kamara", 2023),
            new Livre("9780000000017", "Carnets de la bibliothèque", "Nadia Belkacem", 2016));

    private Catalogue() {
    }

    public static String json() {
        return LIVRES.stream().map(Livre::json).collect(Collectors.joining(",", "[", "]"));
    }

    public static String exporter(Path dossier) throws IOException {
        Files.createDirectories(dossier);
        Path fichier = dossier.resolve("catalogue.json");
        String contenu = "{\"livres\":" + json() + ",\"source\":\"bibliotheque-k8s\"}";
        Files.writeString(fichier, contenu, StandardCharsets.UTF_8);
        return fichier.toAbsolutePath().toString();
    }
}
