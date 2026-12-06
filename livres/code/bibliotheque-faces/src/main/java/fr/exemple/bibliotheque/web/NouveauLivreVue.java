package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.catalogue.Isbn;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

/** Le bean du formulaire nouveau-livre.xhtml : un champ par propriété, une action « ajouter ». */
@Named
@RequestScoped
public class NouveauLivreVue {

    @Inject
    Bibliotheque bibliotheque;

    private Isbn isbn;
    private String titre;
    private String auteur;
    private String genre = "roman";
    private Integer annee;

    public List<String> getGenres() {
        return List.of("roman", "conte", "poésie", "essai");
    }

    public String ajouter() {
        FacesContext faces = FacesContext.getCurrentInstance();
        if (!bibliotheque.ajouterLivre(isbn, titre, auteur, genre, annee)) {
            faces.addMessage("livre:isbn", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Cet ISBN existe déjà", "Le catalogue contient déjà un livre de même ISBN."));
            return null;                                   // on reste sur la page
        }
        faces.getExternalContext().getFlash().setKeepMessages(true);  // le message survit à la redirection
        faces.addMessage(null, new FacesMessage("« " + titre + " » ajouté au catalogue."));
        return "/catalogue?faces-redirect=true";
    }

    public Isbn getIsbn() { return isbn; }
    public void setIsbn(Isbn isbn) { this.isbn = isbn; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }
}
