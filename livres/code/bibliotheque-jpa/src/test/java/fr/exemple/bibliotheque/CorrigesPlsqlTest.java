package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Annexe A : les corrigés du chapitre 7, qui ont besoin des objets PL/SQL du tome SQL. */
class CorrigesPlsqlTest extends BaseDeTest {

    @Override
    protected List<String> blocsSupplementaires() {
        return blocs("plsql-tome-sql.sql");
    }

    // Chapitre 7, exercice 2
    @Test
    void ch07TotalDesPenalites() {
        BigDecimal total = emf().callInTransaction(em -> (BigDecimal) em.createNativeQuery("""
                SELECT SUM(penalite(jours_retard)) FROM emprunt_etat
                WHERE etat = 'EN_RETARD'""")
                .getSingleResult());

        assertEquals(0, new BigDecimal("15").compareTo(total)); // (17 + 9 + 4) × 0,50
    }
}
