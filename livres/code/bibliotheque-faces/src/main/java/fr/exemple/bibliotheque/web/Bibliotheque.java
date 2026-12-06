package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.catalogue.Isbn;
import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.emprunts.Emprunt;
import fr.exemple.bibliotheque.emprunts.ServiceEmprunt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.LocalDate;

/**
 * Les opérations qui écrivent en base, chacune dans une transaction (@Transactional).
 * Les règles d'emprunt sont celles du tome JPA : on réutilise ServiceEmprunt tel quel.
 */
@ApplicationScoped
public class Bibliotheque {

    /** Ce que le guichet affiche après un emprunt. */
    public record Recu(long numero, String codeBarre, String titre, LocalDate finPrevue) {
    }

    @Inject
    EntityManager em;

    @Inject
    Clock horloge;

    @Transactional
    public boolean ajouterLivre(Isbn isbn, String titre, String auteur, String genre, Integer annee) {
        long memeIsbn = em.createQuery("select count(l) from Livre l where l.isbn = :isbn", Long.class)
                .setParameter("isbn", isbn).getSingleResult();
        if (memeIsbn > 0) {
            return false;
        }
        em.persist(new Livre(isbn, titre, auteur, genre, annee));
        return true;
    }

    @Transactional
    public Recu emprunter(long membreId, long livreId) {
        Emprunt e = new ServiceEmprunt(em, horloge).emprunter(membreId, livreId);
        em.flush();                                        // pour connaître le numéro (IDENTITY)
        return new Recu(e.id(), e.exemplaire().codeBarre(), e.exemplaire().livre().titre(), e.finPrevue());
    }

    @Transactional
    public void rendre(long empruntId) {
        new ServiceEmprunt(em, horloge).rendre(empruntId);
    }
}
