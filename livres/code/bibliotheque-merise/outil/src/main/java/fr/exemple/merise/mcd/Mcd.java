package fr.exemple.merise.mcd;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Un modèle conceptuel des données, lu dans un fichier texte :
 * <pre>
 * entite MEMBRE
 *   *num_membre   NUMBER(6)
 *   telephone     VARCHAR2(20) ?
 * association EMPRUNTER
 *   - MEMBRE      0,n
 *   - EXEMPLAIRE  0,n
 *   date_emprunt  DATE
 * </pre>
 */
public record Mcd(List<Entite> entites, List<Association> associations) {

    public static Mcd lire(Path fichier) throws IOException {
        return de(Files.readAllLines(fichier, StandardCharsets.UTF_8));
    }

    public static Mcd de(List<String> lignes) {
        List<Entite> entites = new ArrayList<>();
        List<Association> associations = new ArrayList<>();
        String genre = null;
        String nom = null;
        List<Propriete> proprietes = new ArrayList<>();
        List<Patte> pattes = new ArrayList<>();
        for (String brute : lignes) {
            String ligne = brute.replaceAll("#.*", "").strip();
            if (ligne.isEmpty()) {
                continue;
            }
            String[] mots = ligne.split("\\s+");
            boolean entete = mots.length == 2
                    && (mots[0].equals("entite") || mots[0].equals("entité") || mots[0].equals("association"));
            if (entete) {
                ranger(genre, nom, proprietes, pattes, entites, associations);
                genre = mots[0].startsWith("ent") ? "entite" : "association";
                nom = mots[1];
                proprietes = new ArrayList<>();
                pattes = new ArrayList<>();
            } else if (genre == null) {
                throw new IllegalArgumentException("ligne hors d'une entité ou d'une association : " + ligne);
            } else if (ligne.startsWith("-")) {
                pattes.add(Patte.lire(ligne));
            } else {
                proprietes.add(Propriete.lire(ligne));
            }
        }
        ranger(genre, nom, proprietes, pattes, entites, associations);
        return new Mcd(List.copyOf(entites), List.copyOf(associations));
    }

    private static void ranger(String genre, String nom, List<Propriete> proprietes, List<Patte> pattes,
                               List<Entite> entites, List<Association> associations) {
        if ("entite".equals(genre)) {
            if (!pattes.isEmpty()) {
                throw new IllegalArgumentException("l'entité " + nom + " a des pattes : seules les associations en ont");
            }
            entites.add(new Entite(nom, List.copyOf(proprietes)));
        } else if ("association".equals(genre)) {
            associations.add(new Association(nom, List.copyOf(pattes), List.copyOf(proprietes)));
        }
    }

    public Optional<Entite> entite(String nom) {
        return entites.stream().filter(e -> e.nom().equals(nom)).findFirst();
    }

    /** Les règles de bonne construction d'un MCD : la liste des problèmes trouvés (vide si tout va bien). */
    public List<String> verifier() {
        List<String> problemes = new ArrayList<>();
        Map<String, String> proprietaires = new LinkedHashMap<>();
        for (Entite e : entites) {
            if (e.identifiant().isEmpty()) {
                problemes.add("l'entité " + e.nom() + " n'a pas d'identifiant (marquez-le d'une *)");
            }
            for (Propriete p : e.proprietes()) {
                noter(p, e.nom(), proprietaires, problemes);
            }
        }
        for (Association a : associations) {
            if (a.pattes().size() < 2) {
                problemes.add("l'association " + a.nom() + " doit relier au moins deux pattes");
            }
            for (Patte p : a.pattes()) {
                if (entite(p.entite()).isEmpty()) {
                    problemes.add("l'association " + a.nom() + " relie une entité inconnue : " + p.entite());
                }
                if (!(p.min().equals("0") || p.min().equals("1")) || !(p.max().equals("1") || p.max().equals("n"))) {
                    problemes.add("cardinalités inattendues " + p.cardinalites() + " entre " + a.nom()
                            + " et " + p.entite() + " (minimum 0 ou 1, maximum 1 ou n)");
                }
            }
            long memes = a.pattes().stream().map(Patte::entite).distinct().count();
            if (memes < a.pattes().size() && a.pattes().stream().anyMatch(p -> p.role() == null)) {
                problemes.add("l'association " + a.nom() + " relie plusieurs fois la même entité : "
                        + "donnez un rôle à chaque patte");
            }
            if (a.pattes().size() >= 3 && a.pattes().stream().anyMatch(Patte::maxUn)) {
                problemes.add("l'association " + a.nom() + " a " + a.pattes().size()
                        + " pattes dont une de cardinalité maximale 1 : décomposez-la en associations binaires");
            }
            if (a.pattes().size() == 2 && a.pattes().stream().anyMatch(Patte::maxUn) && !a.proprietes().isEmpty()) {
                Patte un = a.pattes().stream().filter(Patte::maxUn).findFirst().orElseThrow();
                problemes.add("l'association " + a.nom() + " a une patte " + un.cardinalites() + " : ses propriétés ("
                        + String.join(", ", a.proprietes().stream().map(Propriete::nom).toList())
                        + ") dépendent de " + un.entite() + " seule ; placez-les dans cette entité");
            }
            for (Propriete p : a.proprietes()) {
                if (p.identifiant()) {
                    problemes.add("la propriété " + p.nom() + " de l'association " + a.nom()
                            + " est marquée * : une association n'a pas d'identifiant propre");
                }
                noter(p, a.nom(), proprietaires, problemes);
            }
        }
        return problemes;
    }

    private static void noter(Propriete p, String objet, Map<String, String> proprietaires, List<String> problemes) {
        String deja = proprietaires.putIfAbsent(p.nom(), objet);
        if (deja != null) {
            problemes.add("la propriété " + p.nom() + " apparaît dans " + deja + " et dans " + objet
                    + " : une propriété n'appartient qu'à un seul objet (renommez-la)");
        }
    }
}
