package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import fr.exemple.bibliotheque.catalogue.Exemplaire;
import fr.exemple.bibliotheque.catalogue.Isbn;
import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Bibliothecaire;
import fr.exemple.bibliotheque.membres.Membre;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Chapitre 3 : les relations. */
class RelationsTest extends BaseDeTest {

    @Test
    void manyToOne() {
        String titre = emf().callInTransaction(em -> em.find(Exemplaire.class, 3L).livre().titre());

        assertEquals("Germinal", titre);
    }

    @Test
    void oneToManyTriee() {
        List<String> codes = emf().callInTransaction(em ->
                em.find(Livre.class, 2L).exemplaires().stream().map(Exemplaire::codeBarre).toList());

        assertEquals(List.of("GER-001", "GER-002", "GER-003"), codes);
    }

    @Test
    void persisterEnCascade() {
        Livre lion = new Livre(new Isbn("9782070612758"), "Le Lion", "Joseph Kessel", "roman", 1958);
        lion.ajouterExemplaire("LIO-001");
        lion.ajouterExemplaire("LIO-002");

        emf().runInTransaction(em -> em.persist(lion)); // un seul persist

        assertNotNull(lion.exemplaires().get(1).id());
        assertEquals(3, nombreDe("insert"));
        JournalSql.enregistrer("ch03-cascade");
    }

    @Test
    void orphelinSupprime() {
        emf().runInTransaction(em -> {
            Livre enfantNoir = em.find(Livre.class, 7L);
            Exemplaire enf002 = enfantNoir.exemplaires().get(1);
            enfantNoir.retirerExemplaire(enf002); // retiré de la liste : supprimé de la base
        });

        assertNull(emf().callInTransaction(em -> em.find(Exemplaire.class, 12L)));
        assertEquals(1, nombreDe("delete"));
    }

    @Test
    void supprimerUnLivreSupprimeSesExemplaires() {
        emf().runInTransaction(em -> em.remove(em.find(Livre.class, 10L))); // Les Contes d'Amadou Koumba

        assertNull(emf().callInTransaction(em -> em.find(Exemplaire.class, 15L)));
        assertEquals(2, nombreDe("delete")); // l'exemplaire, puis le livre
        JournalSql.enregistrer("ch03-remove-cascade");
    }

    @Test
    void unePersonneDeuxRoles() {
        emf().runInTransaction(em -> {
            Membre membre = em.find(Membre.class, 1L);
            Bibliothecaire bibliothecaire = em.find(Bibliothecaire.class, 2L);

            assertSame(membre.personne(), bibliothecaire.personne());
            assertEquals("Awa Koné", bibliothecaire.personne().nom());
        });
    }
}
