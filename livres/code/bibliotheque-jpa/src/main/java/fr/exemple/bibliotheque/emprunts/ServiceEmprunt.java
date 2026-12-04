package fr.exemple.bibliotheque.emprunts;

import fr.exemple.bibliotheque.catalogue.Exemplaire;
import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import fr.exemple.bibliotheque.reservations.ServiceReservation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Les règles d'emprunt du tome UML, cette fois sur la base.
 * Chaque méthode s'exécute dans la transaction de l'appelant.
 */
public class ServiceEmprunt {

    static final int DUREE_JOURS = 21;
    static final int MAX_EMPRUNTS = 3;

    private final EntityManager em;
    private final Clock horloge;
    private final ServiceReservation reservations;

    public ServiceEmprunt(EntityManager em, Clock horloge) {
        this.em = em;
        this.horloge = horloge;
        this.reservations = new ServiceReservation(em);
    }

    public Emprunt emprunter(long membreId, long livreId) {
        // Verrou sur le membre : deux guichets ne peuvent pas dépasser la limite ensemble.
        Membre membre = em.find(Membre.class, membreId, LockModeType.PESSIMISTIC_WRITE);
        Livre livre = em.find(Livre.class, livreId);

        long enCours = em.createQuery("""
                select count(e) from Emprunt e
                where e.membre = :membre and e.retour is null""", Long.class)
                .setParameter("membre", membre)
                .getSingleResult();
        if (enCours >= MAX_EMPRUNTS) {
            throw new EmpruntImpossibleException("limite de " + MAX_EMPRUNTS + " emprunts atteinte");
        }

        List<Exemplaire> libres = em.createQuery("""
                select x from Exemplaire x
                where x.livre = :livre
                  and not exists (select 1 from Emprunt e
                                  where e.exemplaire = x and e.retour is null)
                order by x.codeBarre""", Exemplaire.class)
                .setParameter("livre", livre)
                .setMaxResults(1)
                .getResultList();
        if (libres.isEmpty()) {
            throw new EmpruntImpossibleException("aucun exemplaire disponible de " + livre.titre());
        }

        Emprunt emprunt = new Emprunt(libres.get(0), membre, aujourdhui(), DUREE_JOURS);
        em.persist(emprunt);
        return emprunt;
    }

    public void rendre(long empruntId) {
        Emprunt emprunt = em.find(Emprunt.class, empruntId);
        emprunt.rendre(aujourdhui());
        reservations.exemplaireRendu(emprunt.exemplaire().livre(), aujourdhui());
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
