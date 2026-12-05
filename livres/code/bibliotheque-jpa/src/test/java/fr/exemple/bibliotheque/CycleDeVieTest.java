package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.catalogue.Exemplaire;
import fr.exemple.bibliotheque.catalogue.Livre;
import jakarta.persistence.EntityManager;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Chapitre 2 : l'EntityManager et le cycle de vie des entités. */
class CycleDeVieTest extends BaseDeTest {

    @Test
    void unSeulObjetParLigneDansUnContexte() {
        emf().runInTransaction(em -> {
            Livre a = em.find(Livre.class, 1L);
            Livre b = em.find(Livre.class, 1L);

            assertSame(a, b);
        });
        assertEquals(1, nombreDe("select")); // le second find n'interroge pas la base
    }

    @Test
    void lesModificationsSontDetectees() {
        emf().runInTransaction(em -> {
            Livre candide = em.find(Livre.class, 3L);
            candide.changerTitre("Candide ou l'Optimisme"); // aucun appel à save() ni à update()
        });
        JournalSql.enregistrer("ch02-detection");

        Livre relu = emf().callInTransaction(em -> em.find(Livre.class, 3L));
        assertEquals("Candide ou l'Optimisme", relu.titre());
        assertEquals(1, relu.version()); // @Version a augmenté
        assertEquals(1, nombreDe("update"));
    }

    @Test
    void flushNEstPasCommit() {
        EntityManager em = emf().createEntityManager();
        try {
            em.getTransaction().begin();
            em.find(Livre.class, 3L).changerTitre("Candide ou l'Optimisme");

            // Avant la requête, Hibernate envoie l'UPDATE (flush automatique)
            String vu = em.createQuery("select l.titre from Livre l where l.id = 3", String.class)
                          .getSingleResult();
            assertEquals("Candide ou l'Optimisme", vu);

            em.getTransaction().rollback(); // ... mais l'UPDATE n'est pas validé
        } finally {
            em.close();
        }
        JournalSql.enregistrer("ch02-flush");

        Livre relu = emf().callInTransaction(e -> e.find(Livre.class, 3L));
        assertEquals("Candide", relu.titre());
    }

    @Test
    void detacherPuisFusionner() {
        Livre detache = emf().callInTransaction(em -> em.find(Livre.class, 3L));
        detache.changerTitre("Candide ou l'Optimisme"); // hors contexte : rien n'est envoyé

        Livre gere = emf().callInTransaction(em -> {
            Livre copie = em.merge(detache);
            assertTrue(em.contains(copie));
            assertFalse(em.contains(detache));
            return copie;
        });

        assertNotSame(detache, gere);
        assertEquals("Candide ou l'Optimisme",
                emf().callInTransaction(em -> em.find(Livre.class, 3L)).titre());
    }

    @Test
    void supprimer() {
        emf().runInTransaction(em -> em.remove(em.find(Livre.class, 11L))); // Les Fleurs du mal

        assertNull(emf().callInTransaction(em -> em.find(Livre.class, 11L)));
    }

    /** Piège : sans equals/hashCode, deux contextes donnent deux objets « différents » pour une même ligne. */
    @Test
    void piegeEqualsHashCode() {
        Exemplaire a = emf().callInTransaction(em -> em.find(Exemplaire.class, 3L));
        Exemplaire b = emf().callInTransaction(em -> em.find(Exemplaire.class, 3L));

        Set<Exemplaire> ensemble = new HashSet<>(List.of(a, b));

        assertEquals(a.id(), b.id());
        assertEquals(2, ensemble.size());
    }
}
