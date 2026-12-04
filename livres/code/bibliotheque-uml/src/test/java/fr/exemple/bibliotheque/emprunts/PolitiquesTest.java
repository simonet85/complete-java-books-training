package fr.exemple.bibliotheque.emprunts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PolitiquesTest {

    @Nested
    class Standard extends ContratPolitiqueRetard {
        @Override
        PolitiqueRetard politique() {
            return new PolitiqueStandard();
        }

        @Test
        void trenteJours() {
            assertEquals(15.0, politique().penalite(30));
        }
    }

    @Nested
    class Etudiant extends ContratPolitiqueRetard {
        @Override
        PolitiqueRetard politique() {
            return new PolitiqueEtudiant();
        }

        @Test
        void plafonneeACinqEuros() {
            assertEquals(5.0, politique().penalite(30));
        }
    }
}
