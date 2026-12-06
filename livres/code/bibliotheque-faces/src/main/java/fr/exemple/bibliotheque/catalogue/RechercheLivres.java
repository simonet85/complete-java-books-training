package fr.exemple.bibliotheque.catalogue;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

/** Une recherche à critères facultatifs : la requête se construit selon ce qui est rempli. */
public class RechercheLivres {

    private final EntityManager em;

    public RechercheLivres(EntityManager em) {
        this.em = em;
    }

    /** genre et anneeMax peuvent être null : le critère est alors ignoré. */
    public List<Livre> rechercher(String genre, Integer anneeMax) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Livre> requete = cb.createQuery(Livre.class);
        Root<Livre> livre = requete.from(Livre.class);

        List<Predicate> conditions = new ArrayList<>();
        if (genre != null) {
            conditions.add(cb.equal(livre.get("genre"), genre));
        }
        if (anneeMax != null) {
            conditions.add(cb.le(livre.get("annee"), anneeMax));
        }
        requete.where(conditions.toArray(Predicate[]::new))
               .orderBy(cb.asc(livre.get("annee")));

        return em.createQuery(requete).getResultList();
    }
}
