package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    long countByMembreIdAndRetourIsNull(String membreId);

    long countByRetourIsNull();

    Optional<Emprunt> findFirstByIsbnAndRetourIsNull(String isbn);

    List<Emprunt> findAllByRetourIsNullAndFinPrevueBeforeOrderByFinPrevueAsc(LocalDate date);

    List<Emprunt> findAllByOrderByIdAsc();
}
