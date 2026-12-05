package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.emprunts.Emprunt;
import fr.exemple.bibliotheque.membres.Membre;
import jakarta.persistence.EntityGraph;
import java.util.List;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;

/** Chapitre 4 : le chargement des relations. */
class ChargementTest extends BaseDeTest {

    private static final String EN_COURS = "select e from Emprunt e where e.retour is null order by e.id";

    @Test
    void lazyNeChargeRienDAvance() {
        emf().runInTransaction(em -> {
            Emprunt emprunt = em.find(Emprunt.class, 7L);

            assertFalse(emf().getPersistenceUnitUtil().isLoaded(emprunt, "membre"));
        });
        assertEquals(1, nombreDe("select"));
    }

    @Test
    void leProblemeNPlusUn() {
        List<String> noms = emf().callInTransaction(em ->
                em.createQuery(EN_COURS, Emprunt.class).getResultList().stream()
                  .map(e -> e.membre().personne().nom())
                  .toList());

        assertEquals(8, noms.size());
        // 1 requête pour les emprunts, puis 5 membres et 5 personnes, un par un
        assertEquals(11, nombreDe("select"));
        JournalSql.enregistrer("ch04-n-plus-un");
    }

    @Test
    void joinFetch() {
        List<String> noms = emf().callInTransaction(em -> em.createQuery("""
                select e from Emprunt e
                join fetch e.membre m
                join fetch m.personne
                where e.retour is null
                order by e.id""", Emprunt.class)
                .getResultList().stream()
                .map(e -> e.membre().personne().nom())
                .toList());

        assertEquals(8, noms.size());
        assertEquals(1, nombreDe("select"));
        JournalSql.enregistrer("ch04-join-fetch");
    }

    @Test
    void grapheDEntites() {
        List<String> noms = emf().callInTransaction(em -> {
            EntityGraph<Emprunt> graphe = em.createEntityGraph(Emprunt.class);
            graphe.addSubgraph("membre", Membre.class).addAttributeNodes("personne");

            return em.createQuery(EN_COURS, Emprunt.class)
                     .setHint("jakarta.persistence.fetchgraph", graphe)
                     .getResultList().stream()
                     .map(e -> e.membre().personne().nom())
                     .toList();
        });

        assertEquals(8, noms.size());
        assertEquals(1, nombreDe("select"));
    }

    @Test
    void lazyInitializationException() {
        Livre germinal = emf().callInTransaction(em -> em.find(Livre.class, 2L));
        // la transaction est finie, le contexte fermé : la liste ne peut plus être chargée

        assertThrows(LazyInitializationException.class, () -> germinal.exemplaires().size());
    }
}
