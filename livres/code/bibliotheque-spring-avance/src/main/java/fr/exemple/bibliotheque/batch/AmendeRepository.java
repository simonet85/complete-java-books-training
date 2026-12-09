package fr.exemple.bibliotheque.batch;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AmendeRepository extends JpaRepository<Amende, Long> {

    boolean existsByEmpruntId(Long empruntId);

    List<Amende> findAllByOrderByIdAsc();
}
