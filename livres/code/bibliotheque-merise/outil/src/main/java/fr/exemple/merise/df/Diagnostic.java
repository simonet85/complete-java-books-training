package fr.exemple.merise.df;

import java.util.List;
import java.util.Set;

/** Le résultat d'une vérification de forme normale : la forme atteinte et les raisons de ne pas aller plus loin. */
public record Diagnostic(FormeNormale forme, List<Set<String>> cles, List<String> raisons) {
}
