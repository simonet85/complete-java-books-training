package fr.exemple.merise;

import fr.exemple.merise.df.Dependance;
import fr.exemple.merise.df.Dependances;
import fr.exemple.merise.mcd.Association;
import fr.exemple.merise.mcd.Entite;
import fr.exemple.merise.mcd.Mcd;
import fr.exemple.merise.mcd.Patte;
import fr.exemple.merise.mcd.Propriete;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Les dessins, écrits en PlantUML : le MCD à la façon de Merise, et le graphe des dépendances. */
public final class Diagrammes {

    private static final String STYLE = """
            skinparam shadowing false
            skinparam defaultFontName Arial
            skinparam defaultFontSize 11
            skinparam ArrowColor #1F3A5F
            skinparam rectangle {
              BackgroundColor #FFFFFF
              BorderColor #1F3A5F
            }
            skinparam usecase {
              BackgroundColor #EEF3FA
              BorderColor #1F3A5F
            }
            left to right direction
            """;

    private Diagrammes() {
    }

    /** Entités en rectangles (identifiant souligné), associations en ovales, cardinalités sur les pattes. */
    public static String mcd(Mcd mcd) {
        List<String> l = new ArrayList<>();
        l.add("@startuml");
        l.add(STYLE.strip());
        for (Entite e : mcd.entites()) {
            l.add("rectangle \"<b>" + e.nom() + "</b>\\n----\\n" + proprietes(e.proprietes()) + "\" as " + e.nom());
        }
        for (Association a : mcd.associations()) {
            String texte = "<b>" + a.nom() + "</b>" + (a.proprietes().isEmpty() ? "" : "\\n----\\n" + proprietes(a.proprietes()));
            l.add("usecase \"" + texte + "\" as " + a.nom());
        }
        for (Association a : mcd.associations()) {
            for (Patte p : a.pattes()) {
                String etiquette = p.cardinalites() + (p.role() == null ? "" : "\\n(" + p.role() + ")");
                l.add(p.entite() + " -- " + a.nom() + " : \"" + etiquette + "\"");
            }
        }
        l.add("@enduml");
        return String.join("\n", l) + "\n";
    }

    private static String proprietes(List<Propriete> proprietes) {
        List<String> noms = new ArrayList<>();
        for (Propriete p : proprietes) {
            noms.add(p.identifiant() ? "<u>" + p.nom() + "</u>" : p.nom());
        }
        return String.join("\\n", noms);
    }

    /** Un rectangle par attribut ; une source composée est un rectangle à part, relié à ses attributs. */
    public static String graphe(Dependances f) {
        List<String> l = new ArrayList<>();
        l.add("@startuml");
        l.add(STYLE.strip());
        Map<String, String> alias = new LinkedHashMap<>();
        for (String a : f.attributs()) {
            alias.put(a, "a" + alias.size());
            l.add("rectangle \"" + a + "\" as " + alias.get(a));
        }
        int composees = 0;
        for (Dependance d : Dependances.regrouper(f.couvertureMinimale())) {
            String depart;
            if (d.source().size() == 1) {
                depart = alias.get(d.source().iterator().next());
            } else {
                depart = "s" + composees++;
                l.add("usecase \"" + String.join(", ", d.source()) + "\" as " + depart);
                for (String a : d.source()) {
                    l.add(alias.get(a) + " .. " + depart);
                }
            }
            for (String a : d.cible()) {
                l.add(depart + " --> " + alias.get(a));
            }
        }
        l.add("@enduml");
        return String.join("\n", l) + "\n";
    }
}
