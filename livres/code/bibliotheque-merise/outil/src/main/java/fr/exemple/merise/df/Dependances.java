package fr.exemple.merise.df;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Un ensemble de dépendances fonctionnelles sur une liste d'attributs : de quoi calculer
 * fermetures, clés, couverture minimale, forme normale et décomposition en 3FN.
 * Les attributs sont gardés dans l'ordre de leur première apparition.
 */
public final class Dependances {

    private final List<String> attributs = new ArrayList<>();
    private final List<Dependance> dependances = new ArrayList<>();

    public Dependances(Collection<Dependance> dependances) {
        for (Dependance d : dependances) {
            this.dependances.add(d);
            d.source().forEach(this::declarer);
            d.cible().forEach(this::declarer);
        }
    }

    /** Une dépendance par ligne ; « # » commence un commentaire ; une ligne « attributs : a, b » déclare des attributs. */
    public static Dependances lire(Path fichier) throws IOException {
        return de(Files.readAllLines(fichier, StandardCharsets.UTF_8).toArray(String[]::new));
    }

    public static Dependances de(String... lignes) {
        List<Dependance> liste = new ArrayList<>();
        List<String> declares = new ArrayList<>();
        for (String ligne : lignes) {
            String utile = ligne.replaceAll("#.*", "").trim();
            if (utile.startsWith("attributs")) {
                declares.addAll(Dependance.attributs(utile.substring(utile.indexOf(':') + 1)));
            } else if (!utile.isEmpty()) {
                liste.add(Dependance.lire(utile));
            }
        }
        Dependances resultat = new Dependances(liste);
        declares.forEach(resultat::declarer);
        return resultat;
    }

    private void declarer(String attribut) {
        if (!attributs.contains(attribut)) {
            attributs.add(attribut);
        }
    }

    public List<String> attributs() {
        return List.copyOf(attributs);
    }

    public List<Dependance> dependances() {
        return List.copyOf(dependances);
    }

    /** Range des attributs dans l'ordre de leur déclaration. */
    Set<String> ordonner(Collection<String> x) {
        return x.stream()
                .sorted(Comparator.comparingInt(attributs::indexOf))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /** X+ : tous les attributs que X détermine. */
    public Set<String> fermeture(Collection<String> x) {
        return ordonner(fermeture(dependances, x));
    }

    private static Set<String> fermeture(Collection<Dependance> f, Collection<String> x) {
        Set<String> resultat = new LinkedHashSet<>(x);
        boolean change = true;
        while (change) {
            change = false;
            for (Dependance d : f) {
                if (resultat.containsAll(d.source()) && !resultat.containsAll(d.cible())) {
                    resultat.addAll(d.cible());
                    change = true;
                }
            }
        }
        return resultat;
    }

    public boolean implique(Dependance d) {
        return fermeture(d.source()).containsAll(d.cible());
    }

    /** X détermine-t-il tous les attributs ? */
    public boolean estSurcle(Collection<String> x) {
        return fermeture(x).containsAll(attributs);
    }

    /**
     * Les clés candidates : les plus petits ensembles qui déterminent tous les attributs.
     * Un attribut qui n'est jamais à droite d'une flèche est dans toutes les clés ;
     * un attribut qui n'est jamais à gauche n'est dans aucune.
     */
    public List<Set<String>> clesCandidates() {
        Set<String> aDroite = new LinkedHashSet<>();
        Set<String> aGauche = new LinkedHashSet<>();
        dependances.forEach(d -> {
            aDroite.addAll(d.cible());
            aGauche.addAll(d.source());
        });
        List<String> noyau = attributs.stream().filter(a -> !aDroite.contains(a)).toList();
        List<String> autres = attributs.stream()
                .filter(a -> aDroite.contains(a) && aGauche.contains(a)).toList();
        List<Set<String>> cles = new ArrayList<>();
        for (int taille = 0; taille <= autres.size(); taille++) {
            for (List<String> ajout : combinaisons(autres, taille)) {
                Set<String> candidat = new LinkedHashSet<>(noyau);
                candidat.addAll(ajout);
                boolean contientUneCle = cles.stream().anyMatch(candidat::containsAll);
                if (!contientUneCle && estSurcle(candidat)) {
                    cles.add(ordonner(candidat));
                }
            }
        }
        return cles;
    }

    private static List<List<String>> combinaisons(List<String> elements, int taille) {
        List<List<String>> resultat = new ArrayList<>();
        combiner(elements, taille, 0, new ArrayList<>(), resultat);
        return resultat;
    }

    private static void combiner(List<String> elements, int taille, int debut,
                                 List<String> courante, List<List<String>> resultat) {
        if (courante.size() == taille) {
            resultat.add(List.copyOf(courante));
            return;
        }
        for (int i = debut; i < elements.size(); i++) {
            courante.add(elements.get(i));
            combiner(elements, taille, i + 1, courante, resultat);
            courante.remove(courante.size() - 1);
        }
    }

    /**
     * La couverture minimale : des dépendances équivalentes aux nôtres, avec un seul attribut
     * à droite, aucun attribut inutile à gauche (dépendances élémentaires), et aucune
     * dépendance qui se déduit des autres (dépendances directes).
     */
    public List<Dependance> couvertureMinimale() {
        List<Dependance> f = new ArrayList<>();
        for (Dependance d : dependances) {
            for (String a : d.cible()) {
                if (!d.source().contains(a)) {
                    f.add(new Dependance(d.source(), Set.of(a)));
                }
            }
        }
        // 1. sources minimales : on retire un attribut de gauche s'il ne sert à rien
        for (int i = 0; i < f.size(); i++) {
            Set<String> source = new LinkedHashSet<>(f.get(i).source());
            for (String a : List.copyOf(source)) {
                if (source.size() == 1) {
                    break;
                }
                Set<String> reduite = new LinkedHashSet<>(source);
                reduite.remove(a);
                if (fermeture(f, reduite).containsAll(f.get(i).cible())) {
                    source = reduite;
                }
            }
            f.set(i, new Dependance(ordonner(source), f.get(i).cible()));
        }
        // 2. sans doublon, puis sans dépendance qui se déduit des autres (transitivité)
        List<Dependance> uniques = new ArrayList<>(new LinkedHashSet<>(f));
        for (int i = 0; i < uniques.size(); ) {
            Dependance d = uniques.get(i);
            List<Dependance> sans = new ArrayList<>(uniques);
            sans.remove(i);
            if (fermeture(sans, d.source()).containsAll(d.cible())) {
                uniques = sans;
            } else {
                i++;
            }
        }
        return uniques;
    }

    /** Regroupe les dépendances qui ont la même source : a → b et a → c donnent a → b, c. */
    public static List<Dependance> regrouper(List<Dependance> f) {
        Map<Set<String>, Set<String>> parSource = new LinkedHashMap<>();
        for (Dependance d : f) {
            parSource.computeIfAbsent(d.source(), s -> new LinkedHashSet<>()).addAll(d.cible());
        }
        return parSource.entrySet().stream()
                .map(e -> new Dependance(e.getKey(), e.getValue()))
                .toList();
    }

    /** La plus haute forme normale atteinte, et ce qui empêche d'aller plus haut. */
    public Diagnostic formeNormale() {
        List<Set<String>> cles = clesCandidates();
        Set<String> premiers = new LinkedHashSet<>();
        cles.forEach(premiers::addAll);
        List<String> pas2 = new ArrayList<>();
        List<String> pas3 = new ArrayList<>();
        List<String> pasBc = new ArrayList<>();
        // 2FN : aucun attribut non clé ne dépend d'une partie seulement d'une clé
        // (on cite, pour chaque attribut, la plus petite partie de clé dont il dépend)
        for (Set<String> cle : cles) {
            Set<String> dejaCites = new LinkedHashSet<>();
            for (int taille = 1; taille < cle.size(); taille++) {
                for (List<String> partie : combinaisons(List.copyOf(cle), taille)) {
                    Set<String> dependants = fermeture(partie);
                    partie.forEach(dependants::remove);
                    dependants.removeAll(premiers);
                    dependants.removeAll(dejaCites);
                    if (!dependants.isEmpty()) {
                        dejaCites.addAll(dependants);
                        pas2.add(Dependance.texte(dependants) + accord(dependants) + Dependance.texte(partie)
                                + ", une partie seulement de la clé (" + Dependance.texte(cle) + ")");
                    }
                }
            }
        }
        Map<Set<String>, Set<String>> transitives = new LinkedHashMap<>();
        for (Dependance d : couvertureMinimale()) {
            if (estSurcle(d.source())) {
                continue;
            }
            String a = d.cible().iterator().next();
            boolean partieDeCle = cles.stream().anyMatch(k -> k.containsAll(d.source()));
            if (!premiers.contains(a)) {
                if (!partieDeCle) {
                    transitives.computeIfAbsent(d.source(), s -> new LinkedHashSet<>()).add(a);
                }
            } else {
                pasBc.add(d + " : " + Dependance.texte(d.source()) + " n'est pas une clé");
            }
        }
        transitives.forEach((source, cibles) -> pas3.add(Dependance.texte(cibles) + accord(cibles)
                + Dependance.texte(source) + ", qui n'est pas une clé (dépendance transitive)"));
        if (!pas2.isEmpty()) {
            List<String> raisons = new ArrayList<>(pas2);
            raisons.addAll(pas3);
            return new Diagnostic(FormeNormale.PREMIERE, cles, raisons);
        }
        if (!pas3.isEmpty()) {
            return new Diagnostic(FormeNormale.DEUXIEME, cles, pas3);
        }
        if (!pasBc.isEmpty()) {
            return new Diagnostic(FormeNormale.TROISIEME, cles, pasBc);
        }
        return new Diagnostic(FormeNormale.BOYCE_CODD, cles, List.of());
    }

    private static String accord(Set<String> sujets) {
        return sujets.size() > 1 ? " dépendent de " : " dépend de ";
    }

    /**
     * Décomposition en 3FN par synthèse : une relation par source de la couverture minimale,
     * plus une relation pour une clé si aucune ne la contient. Sans perte de données
     * ni de dépendances.
     */
    public List<Relation> decomposition() {
        List<Relation> relations = new ArrayList<>();
        for (Dependance d : regrouper(couvertureMinimale())) {
            Set<String> tous = new LinkedHashSet<>(d.source());
            tous.addAll(d.cible());
            relations.add(new Relation(List.copyOf(ordonner(tous)), List.copyOf(d.source())));
        }
        relations.removeIf(r -> relations.stream()
                .anyMatch(autre -> autre != r && autre.attributs().size() > r.attributs().size()
                        && autre.attributs().containsAll(r.attributs())));
        List<Set<String>> cles = clesCandidates();
        boolean cleCouverte = relations.stream()
                .anyMatch(r -> cles.stream().anyMatch(k -> r.attributs().containsAll(k)));
        if (!cleCouverte && !cles.isEmpty()) {
            relations.add(new Relation(List.copyOf(cles.get(0)), List.copyOf(cles.get(0))));
        }
        return relations;
    }
}
