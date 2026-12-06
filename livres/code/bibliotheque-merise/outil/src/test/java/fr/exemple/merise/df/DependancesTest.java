package fr.exemple.merise.df;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DependancesTest {

    /** Une fiche d'emprunt « à plat » : un membre emprunte un exemplaire à une date. */
    private final Dependances fiche = Dependances.de(
            "num_membre -> nom_membre, telephone",
            "code_barre -> isbn",
            "isbn -> titre",
            "num_membre, code_barre, date_emprunt -> date_retour");

    @Test
    void laFermetureSuitLesFlechesDeProcheEnProche() {
        assertEquals(Set.of("code_barre", "isbn", "titre"), fiche.fermeture(Set.of("code_barre")));
    }

    @Test
    void lesAttributsJamaisAGaucheNeSontDansAucuneCle() {
        assertEquals(List.of(Set.of("num_membre", "code_barre", "date_emprunt")), fiche.clesCandidates());
    }

    @Test
    void laCouvertureMinimaleRetireLesDependancesDeduites() {
        Dependances f = Dependances.de("a -> b", "b -> c", "a -> c", "a, b -> c");
        assertEquals(List.of(Dependance.lire("a -> b"), Dependance.lire("b -> c")), f.couvertureMinimale());
    }

    @Test
    void uneDependanceVersUnePartieDeLaCleEmpecheLa2FN() {
        Diagnostic d = fiche.formeNormale();
        assertEquals(FormeNormale.PREMIERE, d.forme());
        assertTrue(d.raisons().stream().anyMatch(r -> r.startsWith("nom_membre, telephone dépendent de num_membre")));
    }

    @Test
    void uneDependanceTransitiveEmpecheLa3FN() {
        Diagnostic d = Dependances.de("code_barre -> isbn", "isbn -> titre").formeNormale();
        assertEquals(FormeNormale.DEUXIEME, d.forme());
    }

    @Test
    void unAttributDeCleDetermineParUnNonCleEmpecheLaFNBC() {
        // un animateur anime toujours dans la même salle ; une salle, à un créneau, a un animateur
        Dependances f = Dependances.de("salle, creneau -> animateur", "animateur -> salle");
        Diagnostic d = f.formeNormale();
        assertEquals(FormeNormale.TROISIEME, d.forme());
        assertEquals(2, d.cles().size());
    }

    @Test
    void laDecompositionGardeToutesLesDependancesEtUneCle() {
        List<Relation> r = fiche.decomposition();
        assertEquals(4, r.size());
        for (Dependance d : fiche.couvertureMinimale()) {
            assertTrue(r.stream().anyMatch(x -> x.attributs().containsAll(d.source())
                    && x.attributs().containsAll(d.cible())), d.toString());
        }
        for (Relation x : r) {
            Dependances projetee = Dependances.de(fiche.couvertureMinimale().stream()
                    .filter(d -> x.attributs().containsAll(d.source()) && x.attributs().containsAll(d.cible()))
                    .map(Dependance::toString).toArray(String[]::new));
            assertFalse(projetee.dependances().isEmpty() && projetee.formeNormale().forme() != FormeNormale.BOYCE_CODD, x.toString());
        }
    }
}
