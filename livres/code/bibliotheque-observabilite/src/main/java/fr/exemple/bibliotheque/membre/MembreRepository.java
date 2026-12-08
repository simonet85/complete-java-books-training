package fr.exemple.bibliotheque.membre;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MembreRepository extends JpaRepository<Membre, Long> {

    boolean existsByEmail(String email);
}
