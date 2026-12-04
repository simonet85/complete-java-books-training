package fr.exemple.bibliotheque.emprunts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.HorlogeReglable;
import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import fr.exemple.bibliotheque.membres.Personne;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Les scénarios du diagramme de séquence (chapitre 4). */
class ServiceEmpruntTest {

    private static final LocalDate J0 = LocalDate.of(2026, 12, 1);

    private final HorlogeReglable horloge = new HorlogeReglable(J0);
    private final ServiceEmprunt service = new ServiceEmprunt(new PolitiqueStandard(), horloge);
    private final Membre awa = new Membre("C-001", new Personne("Awa Koné", "awa@exemple.fr"), J0);
    private final Membre koffi = new Membre("C-002", new Personne("Koffi Yao", "koffi@exemple.fr"), J0);
    private final Livre germinal = new Livre("9782253004226", "Germinal", "Émile Zola", 1885);

    @Test
    void deuxExemplairesPourDeuxMembres() {
        germinal.ajouterExemplaire("GER-001");
        germinal.ajouterExemplaire("GER-002");

        Emprunt e1 = service.emprunter(awa, germinal);
        Emprunt e2 = service.emprunter(koffi, germinal);

        assertNotSame(e1.exemplaire(), e2.exemplaire());
    }

    @Test
    void aucunExemplaireDisponible() {
        germinal.ajouterExemplaire("GER-001");
        service.emprunter(awa, germinal);

        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter(koffi, germinal));
        assertEquals("aucun exemplaire disponible de Germinal", ex.getMessage());
    }

    @Test
    void rendreLibereLExemplaire() {
        germinal.ajouterExemplaire("GER-001");
        Emprunt e = service.emprunter(awa, germinal);
        e.rendre(J0.plusDays(2));

        assertTrue(service.estDisponible(e.exemplaire()));
    }

    @Test
    void limiteDeTroisEmprunts() {
        for (int i = 1; i <= 3; i++) {
            Livre l = new Livre("isbn-" + i, "Livre " + i, "Auteur", 2000);
            l.ajouterExemplaire("EX-" + i);
            service.emprunter(awa, l);
        }
        germinal.ajouterExemplaire("GER-001");
        assertThrows(EmpruntImpossibleException.class, () -> service.emprunter(awa, germinal));
    }

    @Test
    void penalitesApresVingtCinqJours() {
        germinal.ajouterExemplaire("GER-001");
        service.emprunter(awa, germinal);
        horloge.avancerDe(25);                               // 4 jours de retard

        assertEquals(2.0, service.penalites(awa));
    }
}
