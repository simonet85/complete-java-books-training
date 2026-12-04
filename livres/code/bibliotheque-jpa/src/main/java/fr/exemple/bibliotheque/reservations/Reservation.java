package fr.exemple.bibliotheque.reservations;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membre_id")
    private Membre membre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livre_id")
    private Livre livre;

    @Column(name = "date_reservation", nullable = false)
    private LocalDate dateReservation;

    // L'état d'une réservation résulte de décisions : il est enregistré, en toutes lettres.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EtatReservation etat = EtatReservation.EN_ATTENTE;

    @Column(name = "limite_retrait")
    private LocalDate limiteRetrait;

    protected Reservation() {
        // exigé par JPA
    }

    public Reservation(Membre membre, Livre livre, LocalDate dateReservation) {
        this.membre = membre;
        this.livre = livre;
        this.dateReservation = dateReservation;
    }

    public void exemplaireRevenu(LocalDate aujourdhui) {
        if (etat != EtatReservation.EN_ATTENTE) {
            throw new IllegalStateException("réservation " + etat);
        }
        etat = EtatReservation.DISPONIBLE;
        limiteRetrait = aujourdhui.plusDays(7);
    }

    public Long id() { return id; }
    public Membre membre() { return membre; }
    public Livre livre() { return livre; }
    public LocalDate dateReservation() { return dateReservation; }
    public EtatReservation etat() { return etat; }
    public LocalDate limiteRetrait() { return limiteRetrait; }
}
