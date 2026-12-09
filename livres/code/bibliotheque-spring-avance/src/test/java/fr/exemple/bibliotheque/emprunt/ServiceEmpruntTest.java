package fr.exemple.bibliotheque.emprunt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import fr.exemple.bibliotheque.audit.JournalAuditRepository;
import fr.exemple.bibliotheque.commun.RegleMetierException;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ServiceEmpruntTest {

    @Autowired
    private ServiceEmprunt service;
    @Autowired
    private EmpruntRepository emprunts;
    @Autowired
    private JournalAuditRepository journal;

    @Test
    void ouvreUnEmpruntEtEcritLAudit() {
        long auditAvant = journal.countByType("EMPRUNT");
        long empruntsAvant = emprunts.countByMembreIdAndRetourIsNull("A-002");

        EmpruntVue vue = service.emprunter("9782221256107", "A-002");

        assertEquals("9782221256107", vue.isbn());
        assertEquals(empruntsAvant + 1, emprunts.countByMembreIdAndRetourIsNull("A-002"));
        assertEquals(auditAvant + 1, journal.countByType("EMPRUNT"));
    }

    @Test
    void refuseUnAdherentInactif() {
        RegleMetierException erreur = assertThrows(RegleMetierException.class,
                () -> service.emprunter("9782221256107", "A-003"));

        assertEquals("ADHERENT_INACTIF", erreur.getCode());
    }

    @Test
    void refuseUnLivreSansExemplaire() {
        RegleMetierException erreur = assertThrows(RegleMetierException.class,
                () -> service.emprunter("9780132350884", "A-002"));

        assertEquals("INDISPONIBLE", erreur.getCode());
    }

    @Test
    void appliqueLeQuotaStandard() {
        service.emprunter("9782221256107", "A-001");
        service.emprunter("9782253039397", "A-001");

        RegleMetierException erreur = assertThrows(RegleMetierException.class,
                () -> service.emprunter("9782221256107", "A-001"));

        assertEquals("QUOTA_ATTEINT", erreur.getCode());
    }

    @Test
    void rendUnEmpruntEtRefuseLeDoublon() {
        long auditAvant = journal.countByType("RETOUR");

        EmpruntVue vue = service.rendre(1);

        assertEquals(28, vue.joursRetard());
        assertEquals(auditAvant + 1, journal.countByType("RETOUR"));
        RegleMetierException erreur = assertThrows(RegleMetierException.class,
                () -> service.rendre(1));
        assertEquals("DEJA_RENDU", erreur.getCode());
    }
}
