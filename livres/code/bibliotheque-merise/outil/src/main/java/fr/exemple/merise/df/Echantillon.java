package fr.exemple.merise.df;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Des données réelles (un fichier CSV séparé par des points-virgules, avec une ligne de titres)
 * pour mettre une dépendance à l'épreuve : une seule paire de lignes contraire suffit à la réfuter.
 */
public final class Echantillon {

    private final List<String> colonnes;
    private final List<List<String>> lignes;

    private Echantillon(List<String> colonnes, List<List<String>> lignes) {
        this.colonnes = colonnes;
        this.lignes = lignes;
    }

    public static Echantillon lire(Path fichier) throws IOException {
        List<String> texte = Files.readAllLines(fichier, StandardCharsets.UTF_8);
        List<String> colonnes = decouper(texte.get(0));
        List<List<String>> lignes = new ArrayList<>();
        for (String l : texte.subList(1, texte.size())) {
            if (!l.isBlank()) {
                lignes.add(decouper(l));
            }
        }
        return new Echantillon(colonnes, lignes);
    }

    private static List<String> decouper(String ligne) {
        return List.of(ligne.split(";", -1)).stream().map(String::trim).toList();
    }

    public int taille() {
        return lignes.size();
    }

    /** Deux lignes de même source et de cible différente, s'il y en a. */
    public Optional<String> contreExemple(Dependance d) {
        Map<List<String>, Integer> vues = new HashMap<>();
        for (int i = 0; i < lignes.size(); i++) {
            List<String> source = valeurs(i, d.source().stream().toList());
            List<String> cible = valeurs(i, d.cible().stream().toList());
            Integer j = vues.putIfAbsent(source, i);
            if (j != null && !valeurs(j, d.cible().stream().toList()).equals(cible)) {
                // + 2 : les lignes du fichier se comptent à partir de 1, après la ligne des titres
                return Optional.of("lignes " + (j + 2) + " et " + (i + 2) + " : même "
                        + Dependance.texte(d.source()) + " (" + String.join(", ", source) + "), mais "
                        + Dependance.texte(d.cible()) + " différent (" + String.join(", ", valeurs(j, d.cible().stream().toList()))
                        + " / " + String.join(", ", cible) + ")");
            }
        }
        return Optional.empty();
    }

    private List<String> valeurs(int ligne, List<String> attributs) {
        List<String> v = new ArrayList<>();
        for (String a : attributs) {
            int k = colonnes.indexOf(a);
            if (k < 0) {
                throw new IllegalArgumentException("colonne absente de l'échantillon : " + a);
            }
            v.add(lignes.get(ligne).get(k));
        }
        return v;
    }
}
