package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.emprunts.ServiceEmprunt;
import fr.exemple.bibliotheque.membres.Membre;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Chapitre 6 : la concurrence, sans threads. Deux EntityManager ouverts l'un après l'autre
 * jouent deux guichets ; ce sont deux connexions, donc deux transactions Oracle distinctes.
 */
class ConcurrenceTest extends BaseDeTest {

    private static final Map<String, Object> SANS_ATTENTE = Map.of("jakarta.persistence.lock.timeout", 0);

    private EntityManager guichet1;
    private EntityManager guichet2;

    @BeforeEach
    void ouvrirLesGuichets() {
        guichet1 = emf().createEntityManager();
        guichet2 = emf().createEntityManager();
        guichet1.getTransaction().begin();
        guichet2.getTransaction().begin();
    }

    @AfterEach
    void fermerLesGuichets() {
        for (EntityManager em : new EntityManager[] {guichet1, guichet2}) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    @Test
    void verrouOptimiste() {
        Livre vu1 = guichet1.find(Livre.class, 3L); // version 0
        Livre vu2 = guichet2.find(Livre.class, 3L); // version 0 aussi

        vu1.changerTitre("Candide ou l'Optimisme");
        guichet1.getTransaction().commit(); // version 1 en base

        vu2.changerTitre("Candide (édition annotée)");
        RollbackException e = assertThrows(RollbackException.class, () -> guichet2.getTransaction().commit());

        assertInstanceOf(OptimisticLockException.class, e.getCause());
        JournalSql.enregistrer("ch06-optimiste");
        assertEquals("Candide ou l'Optimisme",
                emf().callInTransaction(em -> em.find(Livre.class, 3L)).titre());
    }

    @Test
    void verrouPessimiste() {
        guichet1.find(Membre.class, 1L, LockModeType.PESSIMISTIC_WRITE);

        assertThrows(LockTimeoutException.class,
                () -> guichet2.find(Membre.class, 1L, LockModeType.PESSIMISTIC_WRITE, SANS_ATTENTE));
        JournalSql.enregistrer("ch06-pessimiste");
    }

    /** Le piège « deux guichets » du tome SQL : le second guichet attend que le premier ait fini. */
    @Test
    void deuxGuichetsPourUnMembre() {
        guichet2.setProperty("jakarta.persistence.lock.timeout", 0);
        ServiceEmprunt service1 = new ServiceEmprunt(guichet1, HORLOGE);
        ServiceEmprunt service2 = new ServiceEmprunt(guichet2, HORLOGE);

        service1.emprunter(1L, 1L); // Awa : 3e emprunt, pas encore validé

        assertThrows(LockTimeoutException.class, () -> service2.emprunter(1L, 4L));
    }
}
