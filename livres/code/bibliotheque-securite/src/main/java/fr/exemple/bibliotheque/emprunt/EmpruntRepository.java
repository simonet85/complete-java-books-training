package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    // requêtes dérivées du nom : « livre.id » s'écrit LivreId, « retour is null » RetourIsNull
    boolean existsByLivreIdAndRetourIsNull(Long idLivre);

    long countByMembreIdAndRetourIsNull(Long idMembre);

    List<Emprunt> findByMembreId(Long idMembre);

    // quand le nom deviendrait illisible : la requête JPQL, écrite à la main
    @Query("""
            select e from Emprunt e
            where e.retour is null and e.finPrevue < :jour
            order by e.finPrevue""")
    List<Emprunt> enRetard(LocalDate jour);
}
