package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.emprunts.EtatEmprunt;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Le bean de retards.xhtml : la vue emprunt_etat du tome SQL, et les pénalités (0,50 € par jour). */
@Named
@RequestScoped
public class RetardsVue {

    static final BigDecimal PAR_JOUR = new BigDecimal("0.50");

    public record LigneRelance(String nom, String titre, LocalDate finPrevue, long jours) {
        public BigDecimal penalite() {
            return PAR_JOUR.multiply(BigDecimal.valueOf(jours));
        }
    }

    @Inject
    EntityManager em;

    private List<LigneRelance> relances;

    @PostConstruct
    void charger() {
        relances = em.createQuery("""
                select new fr.exemple.bibliotheque.web.RetardsVue$LigneRelance(p.nom, l.titre, ee.finPrevue, ee.joursRetard)
                from EmpruntEtat ee, Emprunt e
                join e.membre m join m.personne p join e.exemplaire x join x.livre l
                where ee.id = e.id and ee.etat = :enRetard
                order by ee.joursRetard desc""", LigneRelance.class)
                .setParameter("enRetard", EtatEmprunt.EN_RETARD)
                .getResultList();
    }

    public List<LigneRelance> getRelances() { return relances; }

    public BigDecimal getTotal() {
        return relances.stream().map(LigneRelance::penalite).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
