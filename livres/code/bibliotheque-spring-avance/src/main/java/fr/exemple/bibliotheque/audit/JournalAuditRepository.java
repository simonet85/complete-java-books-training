package fr.exemple.bibliotheque.audit;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {

    long countByType(String type);

    List<JournalAudit> findAllByOrderByIdDesc();
}
