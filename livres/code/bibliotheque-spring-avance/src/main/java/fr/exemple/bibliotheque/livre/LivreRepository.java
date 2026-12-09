package fr.exemple.bibliotheque.livre;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LivreRepository extends JpaRepository<Livre, String> {

    List<Livre> findAllByOrderByIsbnAsc();
}
