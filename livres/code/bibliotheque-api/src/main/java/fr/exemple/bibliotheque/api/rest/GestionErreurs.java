package fr.exemple.bibliotheque.api.rest;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import fr.exemple.bibliotheque.api.catalogue.LivreDejaPresentException;
import fr.exemple.bibliotheque.api.catalogue.LivreIntrouvableException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GestionErreurs {

    private static final String BASE = "https://bibliotheque.exemple/problemes/";

    @ExceptionHandler(LivreIntrouvableException.class)
    public ProblemDetail introuvable(LivreIntrouvableException ex, HttpServletRequest requete) {
        return probleme(HttpStatus.NOT_FOUND, "livre-introuvable", "Livre introuvable",
                ex.getMessage(), requete);
    }

    @ExceptionHandler(LivreDejaPresentException.class)
    public ProblemDetail dejaPresent(LivreDejaPresentException ex, HttpServletRequest requete) {
        return probleme(HttpStatus.CONFLICT, "livre-deja-present", "Livre déjà présent",
                ex.getMessage(), requete);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail requeteInvalide(IllegalArgumentException ex, HttpServletRequest requete) {
        return probleme(HttpStatus.BAD_REQUEST, "requete-invalide", "Requête invalide",
                ex.getMessage(), requete);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail contrainte(ConstraintViolationException ex, HttpServletRequest requete) {
        ProblemDetail detail = probleme(HttpStatus.BAD_REQUEST, "parametre-invalide",
                "Paramètre invalide", "Un ou plusieurs paramètres sortent de leur domaine.", requete);
        List<String> erreurs = new ArrayList<>();
        ex.getConstraintViolations().forEach(v ->
                erreurs.add(v.getPropertyPath() + " : " + v.getMessage()));
        detail.setProperty("erreurs", erreurs);
        return detail;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail typeInvalide(MethodArgumentTypeMismatchException ex, HttpServletRequest requete) {
        return probleme(HttpStatus.BAD_REQUEST, "parametre-invalide", "Paramètre invalide",
                "La valeur « " + ex.getValue() + " » n'est pas valide pour " + ex.getName() + ".", requete);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail corpsInvalide(MethodArgumentNotValidException ex, HttpServletRequest requete) {
        ProblemDetail detail = probleme(HttpStatus.BAD_REQUEST, "corps-invalide",
                "Corps invalide", "Le corps de la requête ne respecte pas le contrat.", requete);
        List<String> erreurs = new ArrayList<>();
        ex.getBindingResult().getFieldErrors().forEach(e ->
                erreurs.add(e.getField() + " : " + e.getDefaultMessage()));
        detail.setProperty("erreurs", erreurs);
        return detail;
    }

    private static ProblemDetail probleme(HttpStatus statut, String code, String titre,
            String message, HttpServletRequest requete) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(statut, message);
        detail.setType(URI.create(BASE + code));
        detail.setTitle(titre);
        detail.setInstance(URI.create(requete.getRequestURI()));
        return detail;
    }
}
