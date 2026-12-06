package fr.exemple.merise.df;

import java.util.List;

/** Une relation (une future table) : ses attributs et sa clé. */
public record Relation(List<String> attributs, List<String> cle) {

    /** Notation du livre : la clé entre crochets, puis les autres attributs. */
    @Override
    public String toString() {
        List<String> autres = attributs.stream().filter(a -> !cle.contains(a)).toList();
        String texte = "[" + String.join(", ", cle) + "]";
        return autres.isEmpty() ? "(" + texte + ")" : "(" + texte + ", " + String.join(", ", autres) + ")";
    }
}
