package fr.exemple.bibliotheque.exercices;

import jakarta.persistence.EntityManager;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Chapitre 5, exercice 2 : une requête JPQL écrite à la main avec l'EntityManager. */
@Path("/statistiques")
public class StatistiquesResource {

    private final EntityManager em;

    StatistiquesResource(EntityManager em) {
        this.em = em;
    }

    @GET
    @Path("/genres")
    public Map<String, Long> parGenre() {
        List<Object[]> lignes = em.createQuery(
                "select l.genre, count(l) from Livre l group by l.genre", Object[].class)
                .getResultList();
        Map<String, Long> resultat = new TreeMap<>();
        for (Object[] ligne : lignes) {
            resultat.put(ligne[0] == null ? "sans genre" : (String) ligne[0], (Long) ligne[1]);
        }
        return resultat;
    }
}
