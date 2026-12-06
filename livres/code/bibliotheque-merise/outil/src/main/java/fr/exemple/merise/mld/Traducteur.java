package fr.exemple.merise.mld;

import fr.exemple.merise.mcd.Association;
import fr.exemple.merise.mcd.Entite;
import fr.exemple.merise.mcd.Mcd;
import fr.exemple.merise.mcd.Patte;
import fr.exemple.merise.mcd.Propriete;
import fr.exemple.merise.mld.Mld.CleEtrangere;
import fr.exemple.merise.mld.Mld.Colonne;
import fr.exemple.merise.mld.Mld.Table;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Le passage du MCD au MLD, par les règles de Merise :
 * <ol>
 *   <li>chaque entité devient une table ; son identifiant devient la clé primaire ;</li>
 *   <li>une association binaire avec une patte de cardinalité maximale 1 disparaît : la table de
 *       cette entité reçoit, en clé étrangère, la clé de l'autre entité, et les propriétés de l'association ;</li>
 *   <li>si les deux pattes ont une cardinalité maximale 1, la clé étrangère est de plus unique ;</li>
 *   <li>toute autre association devient une table, dont la clé primaire réunit les clés des entités reliées.</li>
 * </ol>
 */
public final class Traducteur {

    private Traducteur() {
    }

    /** Une table en cours de construction. */
    private static final class Brouillon {
        final String nom;
        final List<Colonne> colonnes = new ArrayList<>();
        final List<String> cle = new ArrayList<>();
        final List<CleEtrangere> etrangeres = new ArrayList<>();
        final List<List<String>> uniques = new ArrayList<>();

        Brouillon(String nom) {
            this.nom = nom;
        }

        void ajouter(Colonne c) {
            if (colonnes.stream().anyMatch(x -> x.nom().equals(c.nom()))) {
                throw new IllegalArgumentException("la colonne " + c.nom() + " serait deux fois dans la table "
                        + nom + " : donnez un rôle à la patte, ou renommez une propriété");
            }
            colonnes.add(c);
        }

        Table table() {
            return new Table(nom, List.copyOf(colonnes), List.copyOf(cle), List.copyOf(etrangeres), List.copyOf(uniques));
        }
    }

    public static Mld traduire(Mcd mcd) {
        List<String> problemes = mcd.verifier();
        if (!problemes.isEmpty()) {
            throw new IllegalArgumentException("le MCD a " + problemes.size()
                    + " problème(s) : corrigez-les d'abord (commande verifier)");
        }
        Map<String, Brouillon> tables = new LinkedHashMap<>();
        List<String> journal = new ArrayList<>();
        for (Entite e : mcd.entites()) {
            Brouillon t = new Brouillon(e.nom());
            for (Propriete p : e.proprietes()) {
                t.ajouter(new Colonne(p.nom(), p.type(), p.obligatoire() || p.identifiant()));
                if (p.identifiant()) {
                    t.cle.add(p.nom());
                }
            }
            tables.put(e.nom(), t);
            journal.add("règle 1 : l'entité " + e.nom() + " devient la table " + e.nom()
                    + ", de clé primaire " + String.join(", ", t.cle));
        }
        for (Association a : mcd.associations()) {
            List<Patte> pattes = a.pattes();
            boolean binaire = pattes.size() == 2;
            if (binaire && pattes.stream().anyMatch(Patte::maxUn)) {
                boolean deuxUn = pattes.get(0).maxUn() && pattes.get(1).maxUn();
                Patte porteur = pattes.stream().filter(Patte::maxUn)
                        .filter(p -> !deuxUn || p.minUn()).findFirst().orElse(pattes.get(0));
                Patte autre = pattes.get(0) == porteur ? pattes.get(1) : pattes.get(0);
                Brouillon t = tables.get(porteur.entite());
                List<String> fk = migrer(tables.get(autre.entite()), autre.role(), t, porteur.minUn());
                if (deuxUn) {
                    t.uniques.add(fk);
                }
                for (Propriete p : a.proprietes()) {
                    t.ajouter(new Colonne(p.nom(), p.type(), p.obligatoire() && porteur.minUn()));
                }
                journal.add("règle " + (deuxUn ? 3 : 2) + " : " + a.nom() + " (" + porteur.entite() + " "
                        + porteur.cardinalites() + ") disparaît ; la table " + t.nom + " reçoit la clé étrangère "
                        + String.join(", ", fk) + (porteur.minUn() ? ", obligatoire" : ", facultative")
                        + (deuxUn ? " et unique" : "")
                        + (a.proprietes().isEmpty() ? "" : ", et les propriétés de l'association"));
            } else {
                Brouillon t = new Brouillon(a.nom());
                for (Patte p : pattes) {
                    t.cle.addAll(migrer(tables.get(p.entite()), p.role(), t, true));
                }
                for (Propriete p : a.proprietes()) {
                    t.ajouter(new Colonne(p.nom(), p.type(), p.obligatoire()));
                }
                tables.put(a.nom(), t);
                journal.add("règle 4 : l'association " + a.nom() + " ("
                        + String.join(" – ", pattes.stream().map(Patte::cardinalites).toList())
                        + ") devient la table " + a.nom() + ", de clé primaire " + String.join(", ", t.cle));
            }
        }
        return new Mld(ordonner(tables.values().stream().map(Brouillon::table).toList()), journal);
    }

    /** Copie la clé primaire de « cible » dans « dans », en clé étrangère ; rend les noms des colonnes ajoutées. */
    private static List<String> migrer(Brouillon cible, String role, Brouillon dans, boolean obligatoire) {
        List<String> noms = new ArrayList<>();
        for (String c : cible.cle) {
            Colonne origine = cible.colonnes.stream().filter(x -> x.nom().equals(c)).findFirst().orElseThrow();
            String nom = role == null ? c : c + "_" + role;
            dans.ajouter(new Colonne(nom, origine.type(), obligatoire));
            noms.add(nom);
        }
        dans.etrangeres.add(new CleEtrangere(List.copyOf(noms), cible.nom, List.copyOf(cible.cle)));
        return noms;
    }

    /** Une table vient après celles qu'elle désigne : l'ordre de création dans la base. */
    private static List<Table> ordonner(List<Table> tables) {
        List<Table> restantes = new ArrayList<>(tables);
        List<Table> rangees = new ArrayList<>();
        while (!restantes.isEmpty()) {
            Table prete = restantes.stream()
                    .filter(t -> t.etrangeres().stream().allMatch(c -> c.table().equals(t.nom())
                            || rangees.stream().anyMatch(r -> r.nom().equals(c.table()))))
                    .findFirst().orElse(restantes.get(0));
            rangees.add(prete);
            restantes.remove(prete);
        }
        return rangees;
    }
}
