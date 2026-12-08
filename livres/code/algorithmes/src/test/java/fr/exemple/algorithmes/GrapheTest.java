package fr.exemple.algorithmes;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GrapheTest {
    private GrapheListe graphe() {
        GrapheListe graphe = new GrapheListe();
        graphe.ajouterArc("catalogue", "livres");
        graphe.ajouterArc("catalogue", "membres");
        graphe.ajouterArc("livres", "emprunts");
        graphe.ajouterArc("membres", "emprunts");
        graphe.ajouterArc("emprunts", "retards");
        graphe.ajouterArc("emprunts", "amendes");
        graphe.ajouterArc("retards", "amendes");
        return graphe;
    }

    @Test
    void bfsExploreParNiveaux() {
        assertEquals(List.of("catalogue", "livres", "membres", "emprunts", "amendes", "retards"),
                graphe().bfs("catalogue"));
    }

    @Test
    void dfsDescendAuPlusProfond() {
        assertEquals(List.of("catalogue", "livres", "emprunts", "amendes", "retards", "membres"),
                graphe().dfs("catalogue"));
    }

    @Test
    void triTopologiqueRespecteLesDependances() {
        List<String> ordre = graphe().ordreTopologique().orElseThrow();
        assertEquals(List.of("catalogue", "livres", "membres", "emprunts", "retards", "amendes"), ordre);
    }

    @Test
    void unCycleEmpêcheLOrdre() {
        GrapheListe graphe = graphe();
        graphe.ajouterArc("amendes", "livres");
        assertTrue(graphe.ordreTopologique().isEmpty());
    }
}
