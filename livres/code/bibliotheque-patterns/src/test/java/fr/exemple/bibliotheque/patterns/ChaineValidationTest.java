package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import fr.exemple.bibliotheque.patterns.validation.ChaineEmprunt;
import fr.exemple.bibliotheque.patterns.validation.DemandeEmprunt;
import fr.exemple.bibliotheque.patterns.validation.Validateur;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChaineValidationTest {

    private Emprunts emprunts;
    private Validateur chaine;

    @BeforeEach
    void preparer() {
        EmpruntBuilder.reinitialiserCompteur();
        emprunts = new Emprunts();
        chaine = ChaineEmprunt.standard();
    }

    private void ajouter(Livre livre, Membre membre, String id) {
        emprunts.ajouter(EmpruntBuilder.pour(livre, membre)
                .le(Donnees.EMPRUNT).identifiant(id).construire());
    }

    @Test
    void accepteUneDemandeValide() {
        assertDoesNotThrow(() -> chaine.valider(
                new DemandeEmprunt(Donnees.germinal(), Donnees.alice(), Donnees.EMPRUNT),
                emprunts.actifs()));
    }

    @Test
    void refuseUnMembreInactifEnPremier() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> chaine.valider(new DemandeEmprunt(
                        Donnees.germinal(), Donnees.inactif(), Donnees.EMPRUNT),
                        emprunts.actifs()));
        assertEquals("membre inactif : Diane", e.getMessage());
    }

    @Test
    void refuseUnLivreDejaEmprunte() {
        ajouter(Donnees.germinal(), Donnees.alice(), "E-1");
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> chaine.valider(new DemandeEmprunt(
                        Donnees.germinal(), Donnees.bilal(), Donnees.EMPRUNT),
                        emprunts.actifs()));
        assertEquals("livre déjà emprunté : Germinal", e.getMessage());
    }

    @Test
    void refuseLaQuatriemeDemandeDUnAdulte() {
        ajouter(Donnees.germinal(), Donnees.alice(), "E-1");
        ajouter(Donnees.candide(), Donnees.alice(), "E-2");
        ajouter(Donnees.miserables(), Donnees.alice(), "E-3");
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> chaine.valider(new DemandeEmprunt(
                        Donnees.etranger(), Donnees.alice(), Donnees.EMPRUNT),
                        emprunts.actifs()));
        assertEquals("limite de 3 emprunts atteinte pour Alice", e.getMessage());
    }

    @Test
    void unLivreRenduRedevientDisponible() {
        Emprunt emprunt = EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-1").construire();
        emprunts.ajouter(emprunt);
        emprunt.rendre(Donnees.RETOUR_A_TEMPS);
        assertDoesNotThrow(() -> chaine.valider(new DemandeEmprunt(
                Donnees.germinal(), Donnees.bilal(), Donnees.EMPRUNT), emprunts.actifs()));
    }

    @Test
    void lOrdreDesMaillonsEstCeluiDeLaChaine() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> chaine.valider(new DemandeEmprunt(
                        Donnees.germinal(), Donnees.inactif(), Donnees.EMPRUNT),
                        List.of()));
        assertEquals("membre inactif : Diane", e.getMessage());
    }
}
