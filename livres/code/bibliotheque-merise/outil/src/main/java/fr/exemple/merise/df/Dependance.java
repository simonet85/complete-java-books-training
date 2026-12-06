package fr.exemple.merise.df;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/** Une dépendance fonctionnelle : la source détermine la cible (deux ensembles d'attributs). */
public record Dependance(Set<String> source, Set<String> cible) {

    public Dependance {
        if (source.isEmpty() || cible.isEmpty()) {
            throw new IllegalArgumentException("une dépendance a une source et une cible");
        }
        source = Collections.unmodifiableSet(new LinkedHashSet<>(source));
        cible = Collections.unmodifiableSet(new LinkedHashSet<>(cible));
    }

    /** Lit « a, b -> c, d » (la flèche peut aussi s'écrire →). */
    public static Dependance lire(String texte) {
        String[] cotes = texte.split("->|→");
        if (cotes.length != 2) {
            throw new IllegalArgumentException("dépendance mal écrite : " + texte);
        }
        return new Dependance(attributs(cotes[0]), attributs(cotes[1]));
    }

    /** « a, b » devient l'ensemble {a, b}. */
    public static Set<String> attributs(String liste) {
        return Arrays.stream(liste.split(","))
                .map(String::trim)
                .filter(a -> !a.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    static String texte(Collection<String> attributs) {
        return String.join(", ", attributs);
    }

    @Override
    public String toString() {
        return texte(source) + " → " + texte(cible);
    }
}
