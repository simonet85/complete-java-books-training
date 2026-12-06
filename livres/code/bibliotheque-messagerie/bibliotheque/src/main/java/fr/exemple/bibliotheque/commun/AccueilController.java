package fr.exemple.bibliotheque.commun;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** La page d'accueil de l'API : le premier contrôleur du livre (chapitre 1). */
@RestController
public class AccueilController {

    private final String nom;

    AccueilController(@Value("${spring.application.name}") String nom) {
        this.nom = nom;
    }

    @GetMapping("/")
    public Accueil accueil() {
        return new Accueil(nom, "Bienvenue à la bibliothèque");
    }

    /** Un record devient un objet JSON : un champ par composant, dans cet ordre. */
    public record Accueil(String application, String message) { }
}
