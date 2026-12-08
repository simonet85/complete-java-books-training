package fr.exemple.algorithmes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** Graphe orienté par listes d'adjacence ; parcours et tri topologique déterministes. */
public final class GrapheListe {
    private final Map<String, Set<String>> adjacence = new TreeMap<>();

    public void ajouterSommet(String sommet) {
        adjacence.computeIfAbsent(sommet, s -> new TreeSet<>());
    }

    public void ajouterArc(String de, String vers) {
        ajouterSommet(de);
        ajouterSommet(vers);
        adjacence.get(de).add(vers);
    }

    public List<String> bfs(String depart) {
        verifier(depart);
        List<String> ordre = new ArrayList<>();
        Set<String> vus = new TreeSet<>();
        Deque<String> file = new ArrayDeque<>();
        file.add(depart);
        vus.add(depart);
        while (!file.isEmpty()) {
            String courant = file.remove();
            ordre.add(courant);
            for (String voisin : adjacence.get(courant)) {
                if (vus.add(voisin)) {
                    file.add(voisin);
                }
            }
        }
        return ordre;
    }

    public List<String> dfs(String depart) {
        verifier(depart);
        List<String> ordre = new ArrayList<>();
        Set<String> vus = new TreeSet<>();
        Deque<String> pile = new ArrayDeque<>();
        pile.push(depart);
        while (!pile.isEmpty()) {
            String courant = pile.pop();
            if (!vus.add(courant)) {
                continue;
            }
            ordre.add(courant);
            List<String> voisins = new ArrayList<>(adjacence.get(courant));
            for (int i = voisins.size() - 1; i >= 0; i--) {
                if (!vus.contains(voisins.get(i))) {
                    pile.push(voisins.get(i));
                }
            }
        }
        return ordre;
    }

    /** Tri de Kahn ; un résultat vide signifie qu'un cycle empêche tout ordre. */
    public Optional<List<String>> ordreTopologique() {
        Map<String, Integer> degres = new TreeMap<>();
        for (String sommet : adjacence.keySet()) {
            degres.put(sommet, 0);
        }
        for (Set<String> voisins : adjacence.values()) {
            for (String voisin : voisins) {
                degres.merge(voisin, 1, Integer::sum);
            }
        }
        PriorityQueue<String> prets = new PriorityQueue<>();
        degres.forEach((sommet, degre) -> {
            if (degre == 0) {
                prets.add(sommet);
            }
        });
        List<String> ordre = new ArrayList<>();
        while (!prets.isEmpty()) {
            String courant = prets.remove();
            ordre.add(courant);
            for (String voisin : adjacence.get(courant)) {
                int reste = degres.merge(voisin, -1, Integer::sum);
                if (reste == 0) {
                    prets.add(voisin);
                }
            }
        }
        return ordre.size() == adjacence.size() ? Optional.of(ordre) : Optional.empty();
    }

    public int nombreDeSommets() {
        return adjacence.size();
    }

    public int nombreDArcs() {
        int total = 0;
        for (Set<String> voisins : adjacence.values()) {
            total += voisins.size();
        }
        return total;
    }

    private void verifier(String sommet) {
        if (!adjacence.containsKey(sommet)) {
            throw new IllegalArgumentException("sommet inconnu : " + sommet);
        }
    }
}
