package fr.exemple.bibliotheque;

import fr.exemple.bibliotheque.domaine.adherent.Adherent;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.adherent.Formule;
import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdherentTest {

    @Test
    void lIdentifiantEstNormalise() {
        assertEquals("A-001", new AdherentId(" a-001 ").valeur());
        assertThrows(RegleMetierException.class, () -> new AdherentId("A1"));
    }

    @Test
    void unEmailInvalideEstRefuse() {
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> Adherent.inscrire(new AdherentId("A-001"), "Alice", "alice",
                        Formule.STANDARD));
        assertEquals("EMAIL_INVALIDE", e.code());
    }

    @Test
    void desactiverRenvoieUneNouvelleVersion() {
        Adherent adherent = Adherent.inscrire(new AdherentId("A-001"), "Alice",
                "alice@exemple.fr", Formule.STANDARD);
        Adherent inactive = adherent.desactiver();
        assertTrue(adherent.actif());
        assertFalse(inactive.actif());
        assertEquals(adherent.id(), inactive.id());
    }
}
