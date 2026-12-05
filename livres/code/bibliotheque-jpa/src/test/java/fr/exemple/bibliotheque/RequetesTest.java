package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.catalogue.RechercheLivres;
import fr.exemple.bibliotheque.emprunts.LigneRetard;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Chapitre 5 : JPQL, Criteria et SQL natif. */
class RequetesTest extends BaseDeTest {

    @Test
    void parametreNomme() {
        List<String> titres = emf().callInTransaction(em -> em.createQuery("""
                select l.titre from Livre l
                where l.auteur = :auteur
                order by l.annee""", String.class)
                .setParameter("auteur", "Albert Camus")
                .getResultList());

        assertEquals(List.of("L'Étranger", "La Peste"), titres);
        JournalSql.enregistrer("ch05-parametre");
    }

    @Test
    void projectionDansUnRecord() {
        List<LigneRetard> relances = emf().callInTransaction(em -> em.createQuery("""
                select new fr.exemple.bibliotheque.emprunts.LigneRetard(p.nom, l.titre, e.finPrevue)
                from Emprunt e
                join e.membre m join m.personne p
                join e.exemplaire x join x.livre l
                where e.retour is null and e.finPrevue < :aujourdhui
                order by e.finPrevue""", LigneRetard.class)
                .setParameter("aujourdhui", AUJOURDHUI)
                .getResultList());

        assertEquals(List.of(
                new LigneRetard("Aminata Diallo", "Une si longue lettre", LocalDate.of(2026, 11, 23)),
                new LigneRetard("Awa Koné", "Germinal", LocalDate.of(2026, 12, 1)),
                new LigneRetard("Fatou Traoré", "Le Petit Prince", LocalDate.of(2026, 12, 6))),
                relances);
        JournalSql.enregistrer("ch05-projection");
    }

    @Test
    void regrouper() {
        List<String> parGenre = emf().callInTransaction(em -> em.createQuery("""
                select l.genre, count(e)
                from Emprunt e join e.exemplaire x join x.livre l
                group by l.genre
                order by l.genre""", Object[].class)
                .getResultList().stream()
                .map(ligne -> ligne[0] + " = " + ligne[1])
                .toList());

        assertEquals(List.of("conte = 3", "poésie = 1", "roman = 11"), parGenre);
    }

    @Test
    void paginer() {
        List<String> page2 = emf().callInTransaction(em -> em.createQuery(
                "select l.titre from Livre l order by l.id", String.class)
                .setFirstResult(5) // on saute la page 1
                .setMaxResults(5)  // taille d'une page
                .getResultList());

        assertEquals(List.of("La Peste", "L'Enfant noir", "Les Soleils des indépendances",
                "Une si longue lettre", "Les Contes d'Amadou Koumba"), page2);
        JournalSql.enregistrer("ch05-pagination");
    }

    @Test
    void criteria() {
        List<String> contesAnciens = emf().callInTransaction(em ->
                new RechercheLivres(em).rechercher("conte", 1945).stream().map(Livre::titre).toList());
        List<String> tousLesContes = emf().callInTransaction(em ->
                new RechercheLivres(em).rechercher("conte", null).stream().map(Livre::titre).toList());

        assertEquals(List.of("Candide", "Le Petit Prince"), contesAnciens);
        assertEquals(List.of("Candide", "Le Petit Prince", "Les Contes d'Amadou Koumba"), tousLesContes);
    }

    @Test
    void requeteNative() {
        Number enRetard = emf().callInTransaction(em -> (Number) em.createNativeQuery("""
                SELECT COUNT(*) FROM emprunt
                WHERE retour IS NULL
                  AND fin_prevue < (SELECT aujourdhui FROM horloge)""")
                .getSingleResult());

        assertEquals(3, enRetard.intValue());
    }
}
