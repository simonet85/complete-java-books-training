package fr.exemple.bibliotheque.securite;

import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Les refus de Spring Security, au même format que les erreurs métier (RFC 9457) :
 * 401 quand le jeton manque ou est invalide, 403 quand il ne donne pas le droit demandé.
 */
@Component
public class RefusSecurite implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper json;

    RefusSecurite(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public void commence(HttpServletRequest requete, HttpServletResponse reponse,
                         AuthenticationException e) throws IOException {
        reponse.setHeader("WWW-Authenticate", "Bearer");       // dit au client comment s'authentifier
        ecrire(requete, reponse, HttpStatus.UNAUTHORIZED, "authentification requise",
                "un jeton d'acces valide est necessaire");
    }

    @Override
    public void handle(HttpServletRequest requete, HttpServletResponse reponse,
                       org.springframework.security.access.AccessDeniedException e) throws IOException {
        ecrire(requete, reponse, HttpStatus.FORBIDDEN, "acces refuse",
                "vos droits ne permettent pas cette operation");
    }

    private void ecrire(HttpServletRequest requete, HttpServletResponse reponse, HttpStatus statut,
                        String titre, String detail) throws IOException {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, detail);
        probleme.setTitle(titre);
        probleme.setInstance(URI.create(requete.getRequestURI()));
        reponse.setStatus(statut.value());
        reponse.setContentType("application/problem+json");
        json.writeValue(reponse.getOutputStream(), probleme);
    }
}
