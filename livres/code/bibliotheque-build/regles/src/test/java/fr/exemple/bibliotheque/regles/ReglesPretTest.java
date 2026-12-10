package fr.exemple.bibliotheque.regles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ReglesPretTest {

    private final ReglesPret regles = new ReglesPret();

    @Test
    void penaliteNulleSansRetard() {
        assertEquals(new BigDecimal("0.00"), regles.penalite(0));
    }

    @Test
    void penaliteProportionnelleAuxJours() {
        assertEquals(new BigDecimal("0.75"), regles.penalite(5));
    }

    @Test
    void penalitePlafonnee() {
        assertEquals(new BigDecimal("15.00"), regles.penalite(101));
    }

    @Test
    void plafondAtteintExactement() {
        assertEquals(ReglesPret.PLAFOND, regles.penalite(100));
    }

    @Test
    void refuseUnRetardNegatif() {
        assertThrows(IllegalArgumentException.class, () -> regles.penalite(-1));
    }
}
