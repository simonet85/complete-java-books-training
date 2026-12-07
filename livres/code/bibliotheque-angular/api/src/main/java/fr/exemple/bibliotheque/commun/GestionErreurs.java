package fr.exemple.bibliotheque.commun;

import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Transforme nos exceptions métier en réponses HTTP, pour tous les contrôleurs à la fois.
 * ProblemDetail est le format d'erreur standard du Web (RFC 9457) :
 * {"type", "title", "status", "detail", "instance"}.
 */
@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler
    ProblemDetail introuvable(RessourceIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail regleViolee(RegleMetierException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /** Un corps JSON invalide (@Valid) : 400, avec le message de chaque champ refusé. */
    @ExceptionHandler
    ProblemDetail invalide(MethodArgumentNotValidException e) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "données invalides");
        Map<String, String> champs = new TreeMap<>();          // TreeMap : champs par ordre alphabétique
        e.getBindingResult().getFieldErrors()
                .forEach(f -> champs.put(f.getField(), f.getDefaultMessage()));
        probleme.setProperty("champs", champs);
        return probleme;
    }
}
