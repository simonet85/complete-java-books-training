package fr.exemple.bibliotheque.livre;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Une interface, et c'est tout : Spring Data écrit la classe au démarrage.
 * save, findById, findAll, count, delete... viennent de JpaRepository ;
 * les autres méthodes sont « dérivées » de leur nom.
 */
public interface LivreRepository extends JpaRepository<Livre, Long> {

    Optional<Livre> findByIsbn(String isbn);            // ... where isbn = ?

    boolean existsByIsbn(String isbn);

    List<Livre> findByAuteurOrderByAnnee(String auteur); // ... where auteur = ? order by annee

    List<Livre> findByTitreContainingIgnoreCase(String morceau);
}
