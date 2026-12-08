package fr.exemple.bibliotheque;

import fr.exemple.bibliotheque.adaptateurs.memoire.BusEvenementsEnMemoire;
import fr.exemple.bibliotheque.adaptateurs.memoire.HorlogeReglable;
import fr.exemple.bibliotheque.application.port.entree.EmprunterLivre;
import fr.exemple.bibliotheque.application.port.entree.InscrireAdherent;
import fr.exemple.bibliotheque.application.port.entree.RendreLivre;
import fr.exemple.bibliotheque.application.resultat.EmpruntVue;
import fr.exemple.bibliotheque.application.resultat.LivreVue;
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

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceEmpruntsTest {

    private static final LocalDate JOUR = LocalDate.of(2026, 12, 7);
    private static final Isbn PETIT_PRINCE = Isbn.de("978-2-1234-5678-9");
    private static final Isbn CLEAN_CODE = Isbn.de("978-2-9876-5432-1");
    private static final Isbn DUNE = Isbn.de("978-2-1111-2222-3");
    private static final Isbn NOM_DE_LA_ROSE = Isbn.de("978-2-3333-4444-5");

    private HorlogeReglable horloge;
    private BusEvenementsEnMemoire bus;
    private Bibliotheque b;

    @BeforeEach
    void preparer() {
        horloge = new HorlogeReglable(JOUR);
        bus = new BusEvenementsEnMemoire();
        b = Assemblage.memoire(horloge, bus);
        b.livres().enregistrer(new Livre(PETIT_PRINCE, "Le Petit Prince", "Saint-Exupéry", "jeunesse", 1));
        b.livres().enregistrer(new Livre(CLEAN_CODE, "Clean Code", "Robert C. Martin", "informatique", 1));
        b.livres().enregistrer(new Livre(DUNE, "Dune", "Frank Herbert", "science-fiction", 1));
        b.livres().enregistrer(new Livre(NOM_DE_LA_ROSE, "Le Nom de la rose", "Umberto Eco", "roman", 1));
        inscrire("A-001", "Alice Martin", Formule.STANDARD);
        inscrire("A-002", "Bob Diallo", Formule.ETUDIANT);
    }

    @AfterEach
    void fermer() {
        b.close();
    }

    private InscrireAdherent.Vue inscrire(String id, String nom, Formule formule) {
        String email = id.toLowerCase().replace("-", "") + "@exemple.fr";
        return b.inscrire().executer(new InscrireAdherent.Commande(
                AdherentId.de(id), nom, email, formule));
    }

    private EmpruntVue emprunter(Isbn isbn, String adherent) {
        return b.emprunter().executer(new EmprunterLivre.Commande(isbn, AdherentId.de(adherent)));
    }

    @Test
    void unEmpruntOuvreUnEvenementEtRetireUnExemplaire() {
        EmpruntVue emprunt = emprunter(PETIT_PRINCE, "A-001");

        assertEquals("E-1", emprunt.id().toString());
        assertTrue(emprunt.enCours());
        assertEquals(1, bus.publies().size());
        assertEquals("EmpruntOuvert", bus.publies().get(0).type());
        assertEquals(0, b.consulter().disponibles(PETIT_PRINCE));
    }

    @Test
    void unExemplaireUniqueNePretDeuxFois() {
        emprunter(PETIT_PRINCE, "A-001");
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> emprunter(PETIT_PRINCE, "A-002"));
        assertEquals("INDISPONIBLE", e.code());
        assertEquals(1, bus.publies().size());
    }

    @Test
    void leQuotaStandardEstVerifie() {
        emprunter(PETIT_PRINCE, "A-001");
        emprunter(CLEAN_CODE, "A-001");
        emprunter(DUNE, "A-001");
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> emprunter(NOM_DE_LA_ROSE, "A-001"));
        assertEquals("QUOTA_ATTEINT", e.code());
    }

    @Test
    void unRetourTardifProduitUnePenalite() {
        EmpruntVue emprunt = emprunter(PETIT_PRINCE, "A-001");
        horloge.regler(LocalDate.of(2026, 12, 29));

        EmpruntVue rendu = b.rendre().executer(new RendreLivre.Commande(emprunt.id()));

        assertEquals(LocalDate.of(2026, 12, 29), rendu.retour());
        assertEquals(0.5, b.consulter().penalites(AdherentId.de("A-001"), horloge.aujourdhui()));
        assertEquals(1, b.consulter().disponibles(PETIT_PRINCE));
        assertEquals(2, bus.publies().size());
        assertEquals("EmpruntRendu", bus.publies().get(1).type());
    }

    @Test
    void unAdherentInconnuEstRefuseSansEvenement() {
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> emprunter(PETIT_PRINCE, "A-999"));
        assertEquals("ADHERENT_INTROUVABLE", e.code());
        assertTrue(bus.publies().isEmpty());
    }

    @Test
    void leCatalogueSuitLesEmprunts() {
        emprunter(PETIT_PRINCE, "A-001");
        LivreVue petitPrince = b.consulter().catalogue().stream()
                .filter(l -> l.isbn().equals(PETIT_PRINCE.valeur()))
                .findFirst().orElseThrow();
        assertEquals(0, petitPrince.disponibles());
        assertEquals(1, petitPrince.exemplaires());
    }
}
