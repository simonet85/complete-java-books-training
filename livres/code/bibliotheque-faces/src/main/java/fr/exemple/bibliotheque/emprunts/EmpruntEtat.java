package fr.exemple.bibliotheque.emprunts;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import org.hibernate.annotations.Immutable;

/** La vue emprunt_etat du tome SQL, lue comme une entité en lecture seule. */
@Entity
@Immutable
@Table(name = "emprunt_etat")
public class EmpruntEtat {

    @Id
    private Long id;

    @Column(name = "membre_id")
    private Long membreId;

    @Column(name = "fin_prevue")
    private LocalDate finPrevue;

    @Enumerated(EnumType.STRING)
    private EtatEmprunt etat;

    @Column(name = "jours_retard")
    private Long joursRetard;

    protected EmpruntEtat() {
        // exigé par JPA
    }

    public Long id() { return id; }
    public Long membreId() { return membreId; }
    public LocalDate finPrevue() { return finPrevue; }
    public EtatEmprunt etat() { return etat; }
    public Long joursRetard() { return joursRetard; }
}
