package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.patterns.domaine.CategorieAdherent;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import fr.exemple.bibliotheque.patterns.pret.ReglePret;
import fr.exemple.bibliotheque.patterns.pret.ReglesPret;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ReglesPretTest {

    @Test
    void choisitLaDureeSelonLaCategorie() {
        assertEquals(21, ReglesPret.pour(Donnees.alice()).dureeJours(Donnees.alice()));
        assertEquals(30, ReglesPret.pour(Donnees.bilal()).dureeJours(Donnees.bilal()));
        assertEquals(45, ReglesPret.pour(Donnees.chloe()).dureeJours(Donnees.chloe()));
    }

    @Test
    void choisitLaPenaliteSelonLaCategorie() {
        assertEquals(new BigDecimal("0.15"),
                ReglesPret.pour(Donnees.alice()).penaliteParJour(Donnees.alice()));
        assertEquals(new BigDecimal("0.10"),
                ReglesPret.pour(Donnees.bilal()).penaliteParJour(Donnees.bilal()));
        assertEquals(new BigDecimal("0.05"),
                ReglesPret.pour(Donnees.chloe()).penaliteParJour(Donnees.chloe()));
    }

    @Test
    void choisitLeMaximumSelonLaCategorie() {
        assertEquals(3, ReglesPret.pour(CategorieAdherent.ADULTE).maximumEmprunts(Donnees.alice()));
        assertEquals(5, ReglesPret.pour(CategorieAdherent.ETUDIANT).maximumEmprunts(Donnees.bilal()));
        assertEquals(4, ReglesPret.pour(CategorieAdherent.SENIOR).maximumEmprunts(Donnees.chloe()));
    }

    @Test
    void nommeChaqueStrategie() {
        assertEquals("adulte", ReglesPret.pour(Donnees.alice()).nom());
        assertEquals("étudiant", ReglesPret.pour(Donnees.bilal()).nom());
        assertEquals("senior", ReglesPret.pour(Donnees.chloe()).nom());
    }

    @Test
    void refuseUneCategorieAbsente() {
        Membre bizarre = new Membre("A-9", "Zoé", CategorieAdherent.ADULTE, true);
        assertThrows(IllegalArgumentException.class,
                () -> ReglesPret.pour((CategorieAdherent) null));
        assertEquals(3, ReglesPret.pour(bizarre).maximumEmprunts(bizarre));
    }
}
