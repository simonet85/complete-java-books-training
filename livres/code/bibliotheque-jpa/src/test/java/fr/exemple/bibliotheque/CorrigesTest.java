package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.catalogue.Exemplaire;
import fr.exemple.bibliotheque.catalogue.Isbn;
import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.emprunts.Emprunt;
import fr.exemple.bibliotheque.emprunts.EtatEmprunt;
import fr.exemple.bibliotheque.emprunts.ServiceEmprunt;
import fr.exemple.bibliotheque.membres.Membre;
import fr.exemple.bibliotheque.membres.Personne;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Annexe A : les corrigés qui contiennent du code. */
class CorrigesTest extends BaseDeTest {

    // Chapitre 0, exercice 3
    @Test
    void ch00LivreIntrouvable() {
        Livre livre = emf().callInTransaction(em -> em.find(Livre.class, 99L));

        assertNull(livre); // pas d'exception : find rend null
    }

    // Chapitre 0, mini-projet
    @Test
    void ch00CompterLesLivres() {
        long nombre = emf().callInTransaction(em ->
                em.createQuery("select count(l) from Livre l", Long.class).getSingleResult());

        assertEquals(12, nombre);
    }

    // Chapitre 1, exercice 2
    @Test
    void ch01ChercherParIsbn() {
        String titre = emf().callInTransaction(em -> em.createQuery(
                "select l.titre from Livre l where l.isbn = :isbn", String.class)
                .setParameter("isbn", new Isbn("9782253004226")) // un Isbn, pas une String
                .getSingleResult());

        assertEquals("Germinal", titre);
    }

    // Chapitre 1, mini-projet
    @Test
    void ch01NouveauMembre() {
        Membre paul = emf().callInTransaction(em -> {
            Personne personne = em.find(Personne.class, 8L); // Paul N'Guessan, sans rôle
            Membre membre = new Membre("C-007", personne, AUJOURDHUI);
            em.persist(membre);
            return membre;
        });

        assertEquals(100L, paul.id());
    }

    // Chapitre 2, exercice 3
    @Test
    void ch02DetacherAvantLeCommit() {
        emf().runInTransaction(em -> {
            Livre candide = em.find(Livre.class, 3L);
            candide.changerTitre("Candide ou l'Optimisme");
            em.detach(candide); // le contexte oublie l'objet... et sa modification
        });

        assertEquals("Candide", emf().callInTransaction(em -> em.find(Livre.class, 3L)).titre());
        assertEquals(0, nombreDe("update"));
    }

    // Chapitre 3, exercice 2
    @Test
    void ch03AjouterUnExemplaire() {
        // pas de persist : le livre est géré, la cascade s'en charge
        emf().runInTransaction(em -> em.find(Livre.class, 12L).ajouterExemplaire("CAH-002"));

        long nombre = emf().callInTransaction(em -> em.createQuery(
                "select count(x) from Exemplaire x where x.livre.id = 12", Long.class).getSingleResult());
        assertEquals(2, nombre);
    }

    // Chapitre 3, mini-projet
    @Test
    void ch03SupprimerUnLivreEmprunte() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> emf().runInTransaction(em -> em.remove(em.find(Livre.class, 2L)))); // Germinal

        assertTrue(racine(e).getMessage().startsWith("ORA-02292"), racine(e).getMessage());
        assertTrue(racine(e).getMessage().contains("EMPRUNT_EXEMPLAIRE_FK"), racine(e).getMessage());
    }

    // Chapitre 4, exercice 2
    @Test
    void ch04ExemplairesEtTitres() {
        List<String> nPlusUn = emf().callInTransaction(em -> em.createQuery(
                "select x from Exemplaire x order by x.id", Exemplaire.class)
                .getResultList().stream().map(x -> x.livre().titre()).toList());
        long requetesNPlusUn = nombreDe("select");

        JournalSql.vider();
        List<String> uneSeule = emf().callInTransaction(em -> em.createQuery(
                "select x from Exemplaire x join fetch x.livre order by x.id", Exemplaire.class)
                .getResultList().stream().map(x -> x.livre().titre()).toList());

        assertEquals(nPlusUn, uneSeule);
        assertEquals(16, uneSeule.size());
        assertEquals(12, requetesNPlusUn); // 1 + 11 livres différents
        assertEquals(1, nombreDe("select"));
    }

    // Chapitre 5, exercice 2
    @Test
    void ch05GrandsEmprunteurs() {
        List<String> lignes = emf().callInTransaction(em -> em.createQuery("""
                select p.nom, count(e)
                from Emprunt e join e.membre m join m.personne p
                group by p.nom
                having count(e) >= 3
                order by count(e) desc, p.nom""", Object[].class)
                .getResultList().stream()
                .map(l -> l[0] + " = " + l[1])
                .toList());

        assertEquals(List.of("Awa Koné = 4", "Aminata Diallo = 3", "Jean Kouassi = 3", "Koffi Yao = 3"), lignes);
    }

    // Chapitre 5, mini-projet
    @Test
    void ch05LivresJamaisEmpruntes() {
        List<String> titres = emf().callInTransaction(em -> em.createQuery("""
                select l.titre from Livre l
                where not exists (select 1 from Emprunt e where e.exemplaire.livre = l)
                order by l.id""", String.class)
                .getResultList());

        assertEquals(List.of("La Peste", "Les Contes d'Amadou Koumba", "Les Fleurs du mal"), titres);
    }

    // Chapitre 8, exercice 2
    @Test
    void ch08EmprunterPuisRendre() {
        long id = emf().callInTransaction(em -> new ServiceEmprunt(em, HORLOGE).emprunter(6L, 1L).id());
        emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).rendre(id));

        Emprunt emprunt = emf().callInTransaction(em -> em.find(Emprunt.class, id));
        assertEquals(EtatEmprunt.RENDU, emprunt.etat(AUJOURDHUI));
        assertEquals(0, emprunt.joursDeRetard(AUJOURDHUI));
    }
}
