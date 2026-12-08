package fr.exemple.bibliotheque;

import fr.exemple.bibliotheque.adaptateurs.jdbc.ConnexionH2;
import fr.exemple.bibliotheque.adaptateurs.jdbc.UniteDeTravailJdbc;
import fr.exemple.bibliotheque.adaptateurs.memoire.BusEvenementsEnMemoire;
import fr.exemple.bibliotheque.adaptateurs.memoire.HorlogeFixe;
import fr.exemple.bibliotheque.application.port.entree.EmprunterLivre;
import fr.exemple.bibliotheque.application.port.entree.InscrireAdherent;
import fr.exemple.bibliotheque.application.port.entree.RendreLivre;
import fr.exemple.bibliotheque.application.resultat.EmpruntVue;
import fr.exemple.bibliotheque.configuration.Assemblage;
import fr.exemple.bibliotheque.configuration.Bibliotheque;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.adherent.Formule;
import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.livre.Isbn;
import fr.exemple.bibliotheque.domaine.livre.Livre;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DepotJdbcTest {

    private static final LocalDate JOUR = LocalDate.of(2026, 12, 7);
    private static final Isbn PETIT_PRINCE = Isbn.de("978-2-1234-5678-9");
    private static final Isbn DUNE = Isbn.de("978-2-1111-2222-3");

    private Connection connexion;
    private Bibliotheque b;

    @BeforeEach
    void preparer() throws Exception {
        String nom = "test_" + UUID.randomUUID().toString().replace("-", "");
        connexion = ConnexionH2.memoire(nom);
        b = Assemblage.jdbc(connexion, new HorlogeFixe(JOUR), new BusEvenementsEnMemoire());
        b.livres().enregistrer(new Livre(PETIT_PRINCE, "Le Petit Prince", "Saint-Exupéry", "jeunesse", 1));
        b.livres().enregistrer(new Livre(DUNE, "Dune", "Frank Herbert", "science-fiction", 1));
        b.inscrire().executer(new InscrireAdherent.Commande(AdherentId.de("A-001"),
                "Alice Martin", "alice@exemple.fr", Formule.STANDARD));
    }

    @AfterEach
    void fermer() throws Exception {
        b.close();
        connexion.close();
    }

    private EmpruntVue emprunter(Isbn isbn) {
        return b.emprunter().executer(new EmprunterLivre.Commande(isbn, AdherentId.de("A-001")));
    }

    @Test
    void laSequenceFournitDesIdentifiantsStables() {
        assertEquals("E-1", emprunter(PETIT_PRINCE).id().toString());
        assertEquals("E-2", emprunter(DUNE).id().toString());
        assertEquals(2, b.emprunts().tous().size());
    }

    @Test
    void lesRequetesSeparentActifsEtHistorique() {
        EmpruntVue emprunt = emprunter(PETIT_PRINCE);
        assertEquals(1, b.emprunts().actifsPour(PETIT_PRINCE).size());
        b.rendre().executer(new RendreLivre.Commande(emprunt.id()));
        assertTrue(b.emprunts().actifsPour(PETIT_PRINCE).isEmpty());
        assertEquals(1, b.emprunts().historiquePour(AdherentId.de("A-001")).size());
        assertEquals(0, b.emprunts().compterActifs(PETIT_PRINCE));
    }

    @Test
    void uneErreurMetierAnnuleLEcriture() {
        UniteDeTravailJdbc unite = new UniteDeTravailJdbc(connexion);
        Isbn nouveau = Isbn.de("978-2-3333-4444-5");
        assertThrows(RegleMetierException.class, () -> unite.executer(() -> {
            b.livres().enregistrer(new Livre(nouveau, "Le Nom de la rose", "Umberto Eco", "roman", 1));
            throw new RegleMetierException("TEST", "échec volontaire");
        }));
        assertTrue(b.livres().parIsbn(nouveau).isEmpty());
    }

    @Test
    void lesDonneesSurviventAUneReouverture(@TempDir Path dossier) throws Exception {
        Path fichier = dossier.resolve("bibliotheque");
        try (Bibliotheque premiere = Assemblage.jdbc(fichier, new HorlogeFixe(JOUR),
                new BusEvenementsEnMemoire())) {
            premiere.livres().enregistrer(new Livre(PETIT_PRINCE, "Le Petit Prince",
                    "Saint-Exupéry", "jeunesse", 1));
            premiere.inscrire().executer(new InscrireAdherent.Commande(AdherentId.de("A-001"),
                    "Alice Martin", "alice@exemple.fr", Formule.STANDARD));
            premiere.emprunter().executer(new EmprunterLivre.Commande(PETIT_PRINCE,
                    AdherentId.de("A-001")));
        }
        try (Bibliotheque seconde = Assemblage.jdbc(fichier, new HorlogeFixe(JOUR),
                new BusEvenementsEnMemoire())) {
            assertEquals(1, seconde.consulter().enCours(AdherentId.de("A-001")).size());
            assertEquals(0, seconde.consulter().disponibles(PETIT_PRINCE));
        }
    }
}
