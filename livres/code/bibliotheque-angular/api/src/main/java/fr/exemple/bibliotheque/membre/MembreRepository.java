package fr.exemple.bibliotheque.membre;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembreRepository extends JpaRepository<Membre, Long> {

    boolean existsByEmail(String email);

    boolean existsByIdentifiant(String identifiant);

    Optional<Membre> findByIdentifiant(String identifiant);
}
