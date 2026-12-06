package fr.exemple.merise.mld;

import java.util.ArrayList;
import java.util.List;

/** Le modèle logique des données : des tables, et le journal des règles qui les ont produites. */
public record Mld(List<Table> tables, List<String> journal) {

    /** Une colonne : son nom, son type, et si elle doit toujours avoir une valeur. */
    public record Colonne(String nom, String type, boolean obligatoire) {
    }

    /** Une clé étrangère : des colonnes de la table qui désignent la clé primaire d'une autre table. */
    public record CleEtrangere(List<String> colonnes, String table, List<String> reference) {
    }

    /** Une table : colonnes, clé primaire, clés étrangères et colonnes uniques. */
    public record Table(String nom, List<Colonne> colonnes, List<String> cle,
                       List<CleEtrangere> etrangeres, List<List<String>> uniques) {

        /** Notation textuelle du MLD : la clé primaire entre crochets, # devant une clé étrangère. */
        @Override
        public String toString() {
            List<String> etrangere = etrangeres.stream().flatMap(c -> c.colonnes().stream()).toList();
            List<String> cleTexte = new ArrayList<>();
            List<String> autres = new ArrayList<>();
            for (Colonne c : colonnes) {
                String n = (etrangere.contains(c.nom()) ? "#" : "") + c.nom();
                (cle.contains(c.nom()) ? cleTexte : autres).add(n);
            }
            String texte = "[" + String.join(", ", cleTexte) + "]";
            return nom + " (" + texte + (autres.isEmpty() ? "" : ", " + String.join(", ", autres)) + ")";
        }
    }

    public Table table(String nom) {
        return tables.stream().filter(t -> t.nom().equals(nom)).findFirst().orElseThrow();
    }
}
