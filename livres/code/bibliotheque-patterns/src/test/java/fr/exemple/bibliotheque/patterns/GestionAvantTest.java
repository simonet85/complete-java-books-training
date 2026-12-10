package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.patterns.avant.GestionAvant;
import org.junit.jupiter.api.Test;

class GestionAvantTest {

    private GestionAvant gestion() {
        GestionAvant gestion = new GestionAvant();
        gestion.ajouter(Donnees.germinal());
        gestion.ajouter(Donnees.candide());
        gestion.inscrire(Donnees.alice());
        gestion.inscrire(Donnees.inactif());
        return gestion;
    }

    @Test
    void calculeUneEcheanceAdulte() {
        GestionAvant gestion = gestion();
        String id = gestion.emprunter(Donnees.germinal().isbn(), Donnees.alice().id(),
                Donnees.EMPRUNT);
        assertEquals("EN_COURS", gestion.etat(id));
    }

    @Test
    void calculeUnePenaliteDeRetard() {
        GestionAvant gestion = gestion();
        String id = gestion.emprunter(Donnees.germinal().isbn(), Donnees.alice().id(),
                Donnees.EMPRUNT);
        gestion.rendre(id, Donnees.RETOUR_EN_RETARD);
        assertEquals("RENDU_EN_RETARD", gestion.etat(id));
        assertEquals(0.60, gestion.penalite(id), 0.001);
    }

    @Test
    void refuseUnMembreInactif() {
        GestionAvant gestion = gestion();
        assertThrows(IllegalArgumentException.class, () -> gestion.emprunter(
                Donnees.germinal().isbn(), Donnees.inactif().id(), Donnees.EMPRUNT));
    }
}
