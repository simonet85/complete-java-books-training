package fr.exemple.bibliotheque.emprunt;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class EmpruntRepository implements PanacheRepository<Emprunt> {

    public boolean livreEmprunte(Long idLivre) {
        return count("livre.id = ?1 and retour is null", idLivre) > 0;
    }

    public long enCoursPourMembre(Long idMembre) {
        return count("membre.id = ?1 and retour is null", idMembre);
    }

    public List<Emprunt> duMembre(Long idMembre) {
        return list("membre.id", idMembre);
    }

    public List<String> titresLesPlusEmpruntes(int n) {
        return getEntityManager().createQuery(
                "select e.livre.titre from Emprunt e group by e.livre.titre order by count(e) desc, e.livre.titre",
                String.class)
                .setMaxResults(n)
                .getResultList();
    }

    public List<Emprunt> enRetard(LocalDate aujourdhui) {
        return list("retour is null and finPrevue < ?1", Sort.by("finPrevue"), aujourdhui);
    }
}
