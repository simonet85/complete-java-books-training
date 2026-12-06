package fr.exemple.merise.mld;

import fr.exemple.merise.mld.Mld.CleEtrangere;
import fr.exemple.merise.mld.Mld.Colonne;
import fr.exemple.merise.mld.Mld.Table;

import java.util.ArrayList;
import java.util.List;

/** Le modèle physique : le MLD écrit en SQL pour Oracle (CREATE TABLE avec leurs contraintes nommées). */
public final class Oracle {

    private Oracle() {
    }

    public static String ddl(Mld mld) {
        StringBuilder sql = new StringBuilder();
        for (Table t : mld.tables()) {
            sql.append(table(t)).append("\n\n");
        }
        return sql.toString().strip() + "\n";
    }

    static String table(Table t) {
        String nom = t.nom().toLowerCase();
        int largeur = t.colonnes().stream().mapToInt(c -> c.nom().length()).max().orElse(0);
        List<String> lignes = new ArrayList<>();
        for (Colonne c : t.colonnes()) {
            lignes.add(String.format("    %-" + largeur + "s  %s%s", c.nom(), c.type(), c.obligatoire() ? " NOT NULL" : ""));
        }
        lignes.add("    CONSTRAINT pk_" + nom + " PRIMARY KEY (" + String.join(", ", t.cle()) + ")");
        for (List<String> u : t.uniques()) {
            lignes.add("    CONSTRAINT uq_" + nom + "_" + String.join("_", u) + " UNIQUE (" + String.join(", ", u) + ")");
        }
        for (CleEtrangere fk : t.etrangeres()) {
            lignes.add("    CONSTRAINT fk_" + nom + "_" + String.join("_", fk.colonnes())
                    + " FOREIGN KEY (" + String.join(", ", fk.colonnes()) + ")"
                    + " REFERENCES " + fk.table().toLowerCase() + " (" + String.join(", ", fk.reference()) + ")");
        }
        return "CREATE TABLE " + nom + " (\n" + String.join(",\n", lignes) + "\n);";
    }
}
