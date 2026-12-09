package fr.exemple.bibliotheque.audit;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "journal_audit")
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type;
    private String reference;
    private String message;
    private LocalDateTime creeLe;

    protected JournalAudit() {
    }

    public JournalAudit(String type, String reference, String message, LocalDateTime creeLe) {
        this.type = type;
        this.reference = reference;
        this.message = message;
        this.creeLe = creeLe;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getReference() {
        return reference;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreeLe() {
        return creeLe;
    }
}
