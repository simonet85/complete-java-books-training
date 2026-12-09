package fr.exemple.bibliotheque.commun;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErreurControleur {

    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Erreur regleMetier(RegleMetierException erreur) {
        return new Erreur(erreur.getCode(), erreur.getMessage(), LocalDateTime.now());
    }

    public record Erreur(String code, String message, LocalDateTime horodatage) {
    }
}
