package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.emprunts.Emprunt;
import fr.exemple.bibliotheque.emprunts.EmpruntEtat;
import fr.exemple.bibliotheque.emprunts.EtatEmprunt;
import fr.exemple.bibliotheque.reservations.EtatReservation;
import fr.exemple.bibliotheque.reservations.Reservation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Chapitre 7 : réutiliser la vue, la procédure, la fonction et le trigger du tome SQL. */
class BaseExistanteTest extends BaseDeTest {

    @Override
    protected List<String> blocsSupplementaires() {
        return blocs("plsql-tome-sql.sql"); // seulement ici : sinon la règle du trigger s'appliquerait deux fois
    }

    @Test
    void entiteSurUneVue() {
        List<String> retards = emf().callInTransaction(em -> em.createQuery("""
                select e from EmpruntEtat e
                where e.etat = :etat
                order by e.id""", EmpruntEtat.class)
                .setParameter("etat", EtatEmprunt.EN_RETARD)
                .getResultList().stream()
                .map(e -> e.id() + " : " + e.joursRetard() + " j")
                .toList());

        assertEquals(List.of("7 : 17 j", "8 : 9 j", "9 : 4 j"), retards);
    }

    @Test
    void appelerUneProcedure() {
        emf().runInTransaction(em -> {
            StoredProcedureQuery emprunter = em.createStoredProcedureQuery("emprunter");
            emprunter.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
            emprunter.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
            emprunter.setParameter(1, 6L); // Moussa Bamba
            emprunter.setParameter(2, 1L); // L'Étranger
            emprunter.execute();
        });
        JournalSql.enregistrer("ch07-procedure");

        Emprunt nouveau = emf().callInTransaction(em -> em.createQuery(
                "select e from Emprunt e join fetch e.exemplaire where e.membre.id = 6", Emprunt.class)
                .getSingleResult());
        assertEquals("ETR-001", nouveau.exemplaire().codeBarre());
        assertEquals(LocalDate.of(2026, 12, 31), nouveau.finPrevue());
    }

    @Test
    void lErreurDeLaProcedureRemonte() {
        RuntimeException e = assertThrows(RuntimeException.class, () -> emf().runInTransaction(em -> {
            StoredProcedureQuery emprunter = em.createStoredProcedureQuery("emprunter");
            emprunter.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
            emprunter.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
            emprunter.setParameter(1, 6L);
            emprunter.setParameter(2, 2L); // Germinal : les trois exemplaires sont sortis
            emprunter.execute();
        }));

        assertTrue(racine(e).getMessage().startsWith("ORA-20002: aucun exemplaire disponible de Germinal"),
                racine(e).getMessage());
    }

    @Test
    void appelerUneFonction() {
        BigDecimal penalite = emf().callInTransaction(em -> (BigDecimal) em.createNativeQuery(
                "SELECT penalite(jours_retard) FROM emprunt_etat WHERE id = 7")
                .getSingleResult());

        assertEquals(0, new BigDecimal("8.5").compareTo(penalite)); // 17 jours × 0,50
    }

    /** Le trigger modifie une ligne dans le dos d'Hibernate : refresh la relit. */
    @Test
    void triggerPuisRefresh() {
        EntityManager em = emf().createEntityManager();
        try {
            em.getTransaction().begin();
            Reservation zola = em.find(Reservation.class, 1L); // Jean Kouassi attend Germinal

            em.find(Emprunt.class, 12L).rendre(AUJOURDHUI); // GER-001 revient
            em.flush(); // l'UPDATE part, le trigger s'exécute dans Oracle

            assertEquals(EtatReservation.EN_ATTENTE, zola.etat()); // l'objet en mémoire n'a pas bougé
            em.refresh(zola);
            assertEquals(EtatReservation.DISPONIBLE, zola.etat());
            assertEquals(LocalDate.of(2026, 12, 17), zola.limiteRetrait());

            em.getTransaction().rollback();
        } finally {
            em.close();
        }
        JournalSql.enregistrer("ch07-refresh");
    }
}
