package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.emprunts.EmpruntImpossibleException;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import java.io.Serializable;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Le bean du guichet : choisir un membre, voir ses emprunts, emprunter, rendre. */
@Named
@ViewScoped
public class GuichetVue implements Serializable {

    public record Choix(Long id, String libelle) {
    }

    public record LigneEmprunt(Long id, String titre, String codeBarre, LocalDate finPrevue) {
    }

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Inject
    transient EntityManager em;

    @Inject
    transient Bibliotheque bibliotheque;

    @Inject
    transient Clock horloge;

    private List<Choix> membres;
    private List<Choix> livres;
    private Long membreId;
    private Long livreId;
    private List<LigneEmprunt> empruntsEnCours = List.of();

    @PostConstruct
    void charger() {
        membres = em.createQuery("""
                select new fr.exemple.bibliotheque.web.GuichetVue$Choix(m.id, concat(p.nom, ' (', m.numeroCarte, ')'))
                from Membre m join m.personne p order by p.nom""", Choix.class).getResultList();
        livres = em.createQuery("""
                select new fr.exemple.bibliotheque.web.GuichetVue$Choix(l.id, l.titre)
                from Livre l order by l.titre""", Choix.class).getResultList();
    }

    /** Appelée en AJAX quand on choisit un membre. */
    public void membreChoisi() {
        empruntsEnCours = membreId == null ? List.of() : em.createQuery("""
                select new fr.exemple.bibliotheque.web.GuichetVue$LigneEmprunt(e.id, l.titre, x.codeBarre, e.finPrevue)
                from Emprunt e join e.exemplaire x join x.livre l
                where e.membre.id = :membre and e.retour is null
                order by e.finPrevue""", LigneEmprunt.class)
                .setParameter("membre", membreId)
                .getResultList();
    }

    public void emprunter() {
        try {
            Bibliotheque.Recu recu = bibliotheque.emprunter(membreId, livreId);
            message(FacesMessage.SEVERITY_INFO, "Emprunt n° " + recu.numero() + " : " + recu.titre()
                    + " (" + recu.codeBarre() + "), à rendre le " + recu.finPrevue().format(JOUR) + ".");
        } catch (EmpruntImpossibleException e) {
            message(FacesMessage.SEVERITY_WARN, "Emprunt refusé : " + e.getMessage() + ".");
        }
        membreChoisi();
    }

    public void rendre(LigneEmprunt emprunt) {
        bibliotheque.rendre(emprunt.id());
        message(FacesMessage.SEVERITY_INFO, emprunt.titre() + " (" + emprunt.codeBarre() + ") est rendu.");
        membreChoisi();
    }

    public boolean enRetard(LigneEmprunt emprunt) {
        return emprunt.finPrevue().isBefore(LocalDate.now(horloge));
    }

    private static void message(FacesMessage.Severity gravite, String texte) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(gravite, texte, null));
    }

    public List<Choix> getMembres() { return membres; }
    public List<Choix> getLivres() { return livres; }
    public Long getMembreId() { return membreId; }
    public void setMembreId(Long membreId) { this.membreId = membreId; }
    public Long getLivreId() { return livreId; }
    public void setLivreId(Long livreId) { this.livreId = livreId; }
    public List<LigneEmprunt> getEmpruntsEnCours() { return empruntsEnCours; }
}
