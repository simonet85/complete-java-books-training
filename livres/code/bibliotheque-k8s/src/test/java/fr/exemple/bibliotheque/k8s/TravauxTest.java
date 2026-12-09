package fr.exemple.bibliotheque.k8s;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TravauxTest {

    @Test
    void borneLaDureeDemandee() {
        assertEquals(1, Travaux.duree("0"));
        assertEquals(2000, Travaux.duree("999999"));
        assertEquals(200, Travaux.duree("invalide"));
        assertEquals(250, Travaux.duree("250"));
    }

    @Test
    void occupeLeProcesseurPendantLaDureeDemandee() {
        long debut = System.nanoTime();
        Travaux.occuper(30);
        long millisecondes = (System.nanoTime() - debut) / 1_000_000;
        assertTrue(millisecondes >= 25, "durée mesurée : " + millisecondes + " ms");
    }
}
