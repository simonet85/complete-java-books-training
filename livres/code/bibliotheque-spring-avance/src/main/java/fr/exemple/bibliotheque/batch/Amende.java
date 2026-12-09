package fr.exemple.bibliotheque.batch;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "amende", uniqueConstraints = @UniqueConstraint(columnNames = "emprunt_id"))
public class Amende {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "emprunt_id", nullable = false)
    private Long empruntId;
    private String isbn;
    @Column(name = "membre_id")
    private String membreId;
    @Column(name = "jours_retard")
    private long joursRetard;
    private BigDecimal montant;
    @Column(name = "cree_le")
    private LocalDateTime creeLe;

    protected Amende() {
    }

    public Amende(Long empruntId, String isbn, String membreId, long joursRetard, BigDecimal montant,
            LocalDateTime creeLe) {
        this.empruntId = empruntId;
        this.isbn = isbn;
        this.membreId = membreId;
        this.joursRetard = joursRetard;
        this.montant = montant;
        this.creeLe = creeLe;
    }

    public Long getId() {
        return id;
    }

    public Long getEmpruntId() {
        return empruntId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getMembreId() {
        return membreId;
    }

    public long getJoursRetard() {
        return joursRetard;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public LocalDateTime getCreeLe() {
        return creeLe;
    }
}
