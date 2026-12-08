package bibliotheque.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bibliotheque.domaine.Emprunt;
import bibliotheque.domaine.Livre;
import bibliotheque.domaine.Membre;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceEmpruntTest {

    private static final LocalDate LUNDI = LocalDate.of(2026, 12, 7);
    private ServiceEmprunt service;

    @BeforeEach
    void preparer() {                                  // exécuté avant CHAQUE test
        service = new ServiceEmprunt(PolitiqueRetard.STANDARD);
        service.ajouterLivre(new Livre("111", "Germinal", "Zola", "roman", 1885));
        service.ajouterLivre(new Livre("222", "Candide", "Voltaire", "conte", 1759));
        service.ajouterLivre(new Livre("333", "Nana", "Zola", "roman", 1880));
        service.ajouterLivre(new Livre("444", "Zadig", "Voltaire", "conte", 1747));
        service.inscrire(new Membre(1L, "Awa", "awa@exemple.fr"));
        service.inscrire(new Membre(2L, "Koffi", null));
    }

    @Test
    void unLivreEmprunteNEstPlusDisponible() throws Exception {
        Emprunt e = service.emprunter("111", 1L, LUNDI);
        assertFalse(service.estDisponible("111"));
        assertEquals(LocalDate.of(2026, 12, 28), e.finPrevue());
    }

    @Test
    void onNePeutPasEmprunterDeuxFoisLeMemeLivre() throws Exception {
        service.emprunter("111", 1L, LUNDI);
        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("111", 2L, LUNDI));
        assertEquals("Germinal est déjà emprunté", ex.getMessage());
    }

    @Test
    void unIsbnInconnuLeveLivreIntrouvable() {
        assertThrows(LivreIntrouvableException.class, () -> service.emprunter("999", 1L, LUNDI));
    }

    @Test
    void unMembreNePeutAvoirPlusDeTroisEmprunts() throws Exception {
        service.emprunter("111", 1L, LUNDI);
        service.emprunter("222", 1L, LUNDI);
        service.emprunter("333", 1L, LUNDI);
        assertThrows(EmpruntImpossibleException.class, () -> service.emprunter("444", 1L, LUNDI));
    }

    @Test
    void rendreLibereLeLivre() throws Exception {
        Emprunt e = service.emprunter("111", 1L, LUNDI);
        service.rendre(e.id(), LUNDI.plusDays(3));
        assertTrue(service.estDisponible("111"));
        assertThrows(IllegalStateException.class, () -> service.rendre(e.id(), LUNDI.plusDays(4)));
    }

    @Test
    void penalitesDeRetard() throws Exception {
        Emprunt e = service.emprunter("111", 1L, LUNDI);          // fin prévue : 28/12
        assertEquals(0.0, service.penalites(1L, LocalDate.of(2026, 12, 28)));
        assertEquals(2.0, service.penalites(1L, LocalDate.of(2027, 1, 1)));   // 4 jours x 0,50
        service.rendre(e.id(), LocalDate.of(2026, 12, 30));
        assertEquals(1.0, service.penalites(1L, LocalDate.of(2027, 3, 1)));   // figé au retour
    }

    @Test
    void unLivreInvalideEstRefuse() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.ajouterLivre(new Livre("555", " ", null, "roman", 2000)));
        assertEquals("titre est obligatoire, auteur est obligatoire", ex.getMessage());
    }

    @Test
    void statistiques() throws Exception {
        Emprunt e1 = service.emprunter("222", 1L, LUNDI);
        service.rendre(e1.id(), LUNDI.plusDays(5));
        service.emprunter("222", 2L, LUNDI.plusDays(6));
        service.emprunter("111", 1L, LUNDI);
        assertEquals(List.of("Candide", "Germinal"), service.plusEmpruntes(2));
        assertEquals(Map.of("conte", 2L, "roman", 1L), service.empruntsParGenre());
    }
}
