package fr.exemple.bibliotheque.k8s;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EtatTest {

    @Test
    void demarrePretEtVivant() {
        Etat etat = new Etat();
        assertTrue(etat.pret());
        assertTrue(etat.vivant());
    }

    @Test
    void unePanneDePreparationRetireSeulementLaPreparation() {
        Etat etat = new Etat();
        etat.panneDePreparation();
        assertFalse(etat.pret());
        assertTrue(etat.vivant());
    }

    @Test
    void unePanneTotaleCasseLesDeuxSondes() {
        Etat etat = new Etat();
        etat.panneTotale();
        assertFalse(etat.pret());
        assertFalse(etat.vivant());
    }

    @Test
    void leRetourRemetToutEnEtat() {
        Etat etat = new Etat();
        etat.panneTotale();
        etat.retour();
        assertTrue(etat.pret());
        assertTrue(etat.vivant());
    }
}
