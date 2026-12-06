package fr.exemple.assistant.presentation;

import fr.exemple.assistant.catalogue.Catalogue;
import fr.exemple.assistant.catalogue.Livre;
import java.nio.charset.StandardCharsets;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Chapitre 2 : un gabarit de prompt (prompts/presentation.st) rempli avec les données du livre. */
@RestController
public class PresentationController {

    private final ChatClient bibliothecaire;
    private final Catalogue catalogue;
    private final Resource gabarit;

    PresentationController(ChatClient bibliothecaire, Catalogue catalogue,
                           @Value("classpath:prompts/presentation.st") Resource gabarit) {
        this.bibliothecaire = bibliothecaire;
        this.catalogue = catalogue;
        this.gabarit = gabarit;
    }

    public record Presentation(String titre, String pour, String texte) { }

    @GetMapping("/livres/{isbn}/presentation")
    public Presentation presenter(@PathVariable String isbn, @RequestParam(defaultValue = "adulte") String pour) {
        Livre livre = catalogue.parIsbn(isbn)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "aucun livre " + isbn));
        String texte = bibliothecaire.prompt()
                .user(u -> u.text(gabarit, StandardCharsets.UTF_8)
                        .param("titre", livre.titre())
                        .param("auteur", livre.auteur())
                        .param("annee", livre.annee())
                        .param("resume", livre.resume())
                        .param("lecteur", "enfant".equals(pour) ? "un enfant de dix ans" : "un lecteur adulte"))
                .call()
                .content();
        return new Presentation(livre.titre(), pour, texte);
    }
}
