package fr.exemple.bibliotheque.reservations;

import fr.exemple.bibliotheque.catalogue.Livre;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;

/** La règle du trigger du tome SQL, écrite en Java. */
public class ServiceReservation {

    private final EntityManager em;

    public ServiceReservation(EntityManager em) {
        this.em = em;
    }

    public void exemplaireRendu(Livre livre, LocalDate aujourdhui) {
        em.createQuery("""
                select r from Reservation r
                where r.livre = :livre and r.etat = :enAttente
                order by r.dateReservation""", Reservation.class)
                .setParameter("livre", livre)
                .setParameter("enAttente", EtatReservation.EN_ATTENTE)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .ifPresent(r -> r.exemplaireRevenu(aujourdhui));
    }
}
