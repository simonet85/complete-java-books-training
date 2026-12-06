package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.emprunts.Emprunt;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Le bean de livre.xhtml?id=… : l'identifiant arrive par f:viewParam, avant le rendu. */
@Named
@RequestScoped
public class FicheLivreVue {

    /** Un exemplaire et, s'il est sorti, la date de retour prévue (null s'il est disponible). */
    public record LigneExemplaire(String codeBarre, LocalDate retourPrevu) {
        public boolean disponible() {
            return retourPrevu == null;
        }
    }

    @Inject
    EntityManager em;

    private Long id;
    private Livre livre;
    private List<LigneExemplaire> exemplaires;

    /** Appelé par f:viewAction, une fois l'identifiant reçu. */
    public void charger() {
        livre = em.find(Livre.class, id);
        if (livre == null) {
            return;
        }
        Map<String, LocalDate> sortis = em.createQuery("""
                select e from Emprunt e join fetch e.exemplaire x
                where x.livre = :livre and e.retour is null""", Emprunt.class)
                .setParameter("livre", livre)
                .getResultStream()
                .collect(Collectors.toMap(e -> e.exemplaire().codeBarre(), Emprunt::finPrevue));
        exemplaires = livre.exemplaires().stream()
                .map(x -> new LigneExemplaire(x.codeBarre(), sortis.get(x.codeBarre())))
                .toList();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Livre getLivre() { return livre; }
    public List<LigneExemplaire> getExemplaires() { return exemplaires; }
}
