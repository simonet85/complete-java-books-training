package fr.exemple.merise;

import fr.exemple.merise.df.Dependance;
import fr.exemple.merise.df.Dependances;
import fr.exemple.merise.df.Diagnostic;
import fr.exemple.merise.df.Echantillon;
import fr.exemple.merise.df.Relation;
import fr.exemple.merise.mcd.Mcd;
import fr.exemple.merise.mld.Mld;
import fr.exemple.merise.mld.Oracle;
import fr.exemple.merise.mld.Traducteur;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** La ligne de commande de l'outil : une commande, un fichier de modèle, parfois un argument. */
public final class Merise {

    private static final String AIDE = """
            Usage : merise COMMANDE FICHIER [ARGUMENT]

            Sur un fichier de dépendances fonctionnelles (.df) :
              fermeture   FICHIER.df "a, b"      les attributs que a et b déterminent
              cles        FICHIER.df             les clés candidates
              couverture  FICHIER.df             la couverture minimale
              forme       FICHIER.df             la forme normale atteinte, et pourquoi
              decomposer  FICHIER.df             une décomposition en 3FN
              eprouver    FICHIER.df DONNEES.csv chaque dépendance face à des données réelles
              graphe      FICHIER.df             le graphe des dépendances (PlantUML)

            Sur un modèle conceptuel (.mcd) :
              verifier    FICHIER.mcd            les règles de construction du MCD
              dessin      FICHIER.mcd            le MCD (PlantUML)
              mld         FICHIER.mcd            le modèle logique, et les règles appliquées
              sql         FICHIER.mcd            le modèle physique pour Oracle
            """;

    /** La console reçoit de l'UTF-8, quel que soit l'encodage par défaut de Java. */
    private static final PrintStream OUT =
            new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);

    private Merise() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            OUT.print(AIDE);
            System.exit(args.length == 0 ? 0 : 2);
        }
        Path fichier = Path.of(args[1]);
        try {
            switch (args[0]) {
                case "fermeture" -> fermeture(Dependances.lire(fichier), argument(args));
                case "cles" -> cles(Dependances.lire(fichier));
                case "couverture" -> couverture(Dependances.lire(fichier));
                case "forme" -> forme(Dependances.lire(fichier));
                case "decomposer" -> decomposer(Dependances.lire(fichier));
                case "eprouver" -> eprouver(Dependances.lire(fichier), Echantillon.lire(Path.of(argument(args))));
                case "graphe" -> OUT.print(Diagrammes.graphe(Dependances.lire(fichier)));
                case "verifier" -> verifier(Mcd.lire(fichier));
                case "dessin" -> OUT.print(Diagrammes.mcd(Mcd.lire(fichier)));
                case "mld" -> mld(Traducteur.traduire(Mcd.lire(fichier)));
                case "sql" -> OUT.print(Oracle.ddl(Traducteur.traduire(Mcd.lire(fichier))));
                default -> {
                    OUT.print(AIDE);
                    System.exit(2);
                }
            }
        } catch (IllegalArgumentException e) {
            OUT.println("erreur : " + e.getMessage());
            System.exit(1);
        }
    }

    private static String argument(String[] args) {
        if (args.length < 3) {
            throw new IllegalArgumentException("argument manquant après " + args[1]);
        }
        return args[2];
    }

    private static String ensemble(Set<String> attributs) {
        return "{" + String.join(", ", attributs) + "}";
    }

    private static void fermeture(Dependances f, String attributs) {
        Set<String> x = Dependance.attributs(attributs);
        Set<String> fermeture = f.fermeture(x);
        OUT.println(ensemble(x) + "+ = " + ensemble(fermeture));
        OUT.println(f.estSurcle(x) ? "tous les attributs : c'est une surclé"
                : "il manque " + (f.attributs().size() - fermeture.size()) + " attribut(s) sur " + f.attributs().size());
    }

    private static void cles(Dependances f) {
        List<Set<String>> cles = f.clesCandidates();
        OUT.println(cles.size() + " clé(s) candidate(s) pour " + f.attributs().size() + " attributs :");
        cles.forEach(k -> OUT.println("  " + ensemble(k)));
    }

    private static void couverture(Dependances f) {
        List<Dependance> c = f.couvertureMinimale();
        OUT.println("couverture minimale (" + c.size() + " dépendances élémentaires, regroupées par source) :");
        Dependances.regrouper(c).forEach(d -> OUT.println("  " + d));
        for (Dependance d : f.dependances()) {
            for (String a : d.cible()) {
                Dependance elementaire = new Dependance(d.source(), Set.of(a));
                if (!c.contains(elementaire)) {
                    OUT.println("écartée : " + elementaire + " (se déduit des autres)");
                }
            }
        }
    }

    private static void forme(Dependances f) {
        Diagnostic d = f.formeNormale();
        OUT.println("clé(s) : " + String.join("  ", d.cles().stream().map(Merise::ensemble).toList()));
        OUT.println("forme normale : " + d.forme().sigle());
        d.raisons().forEach(r -> OUT.println("  - " + r));
    }

    private static void decomposer(Dependances f) {
        List<Relation> relations = f.decomposition();
        OUT.println(relations.size() + " relation(s) en 3FN :");
        for (int i = 0; i < relations.size(); i++) {
            OUT.println("  R" + (i + 1) + " " + relations.get(i));
        }
    }

    private static void eprouver(Dependances f, Echantillon donnees) {
        OUT.println(donnees.taille() + " ligne(s) de données");
        for (Dependance d : f.dependances()) {
            Optional<String> contre = donnees.contreExemple(d);
            OUT.println((contre.isPresent() ? "  FAUSSE  " : "  tenue   ") + d);
            contre.ifPresent(c -> OUT.println("           " + c));
        }
    }

    private static void verifier(Mcd mcd) {
        List<String> problemes = mcd.verifier();
        OUT.println(mcd.entites().size() + " entité(s), " + mcd.associations().size() + " association(s) : "
                + (problemes.isEmpty() ? "aucun problème" : problemes.size() + " problème(s)"));
        problemes.forEach(p -> OUT.println("  - " + p));
        if (!problemes.isEmpty()) {
            System.exit(1);
        }
    }

    private static void mld(Mld mld) {
        mld.journal().forEach(OUT::println);
        OUT.println();
        mld.tables().forEach(t -> OUT.println(t));
    }
}
