package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import org.junit.jupiter.api.Test;

class EmpruntsTest {

    private Emprunt emprunt(String id) {
        return EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant(id).construire();
    }

    @Test
    void refuseDeuxFoisLeMemeIdentifiant() {
        Emprunts emprunts = new Emprunts();
        emprunts.ajouter(emprunt("E-1"));
        assertThrows(IllegalArgumentException.class, () -> emprunts.ajouter(emprunt("E-1")));
    }

    @Test
    void unLivreRenduNEstPlusEmprunte() {
        Emprunts emprunts = new Emprunts();
        Emprunt emprunt = emprunt("E-1");
        emprunts.ajouter(emprunt);
        assertTrue(emprunts.estEmprunte(Donnees.germinal().isbn()));
        emprunt.rendre(Donnees.RETOUR_A_TEMPS);
        assertFalse(emprunts.estEmprunte(Donnees.germinal().isbn()));
        assertEquals(0, emprunts.actifs().size());
    }

    @Test
    void filtreLesEmpruntsActifsDUneMembre() {
        Emprunts emprunts = new Emprunts();
        emprunts.ajouter(emprunt("E-1"));
        emprunts.ajouter(EmpruntBuilder.pour(Donnees.candide(), Donnees.bilal())
                .le(Donnees.EMPRUNT).identifiant("E-2").construire());
        assertEquals(1, emprunts.actifsDuMembre(Donnees.alice().id()).size());
        assertEquals(2, emprunts.actifs().size());
        assertEquals(2, emprunts.taille());
    }

    @Test
    void retirerUnEmpruntInconnuEchoue() {
        Emprunts emprunts = new Emprunts();
        assertThrows(IllegalArgumentException.class, () -> emprunts.retirer("E-404"));
    }
}
