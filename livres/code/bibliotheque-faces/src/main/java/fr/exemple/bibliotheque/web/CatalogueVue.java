package fr.exemple.bibliotheque.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import java.io.Serializable;
import java.util.List;

/** Le bean de catalogue.xhtml : vit tant que l'utilisateur reste sur la page (@ViewScoped). */
@Named
@ViewScoped
public class CatalogueVue implements Serializable {

    @Inject
    transient EntityManager em;

    private List<LigneCatalogue> livres;
    private List<LigneCatalogue> livresFiltres;   // rempli par le tableau quand on filtre

    @PostConstruct
    void charger() {
        livres = em.createQuery("""
                select new fr.exemple.bibliotheque.web.LigneCatalogue(
                    l.id, l.isbn, l.titre, l.auteur, l.genre, l.annee, size(l.exemplaires))
                from Livre l
                order by l.titre""", LigneCatalogue.class)
                .getResultList();
    }

    public List<LigneCatalogue> getLivres() { return livres; }
    public List<LigneCatalogue> getLivresFiltres() { return livresFiltres; }
    public void setLivresFiltres(List<LigneCatalogue> livresFiltres) { this.livresFiltres = livresFiltres; }
}
