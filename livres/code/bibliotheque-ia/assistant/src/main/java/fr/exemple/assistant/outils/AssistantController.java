package fr.exemple.assistant.outils;

import fr.exemple.assistant.question.Demande;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AssistantController {

    private final ChatClient bibliothecaire;
    private final OutilsCatalogue outils;

    AssistantController(ChatClient bibliothecaire, OutilsCatalogue outils) {
        this.bibliothecaire = bibliothecaire;
        this.outils = outils;
    }

    public record Reponse(String texte) { }

    @PostMapping("/assistant")
    public Reponse demander(@Valid @RequestBody Demande demande) {
        return new Reponse(bibliothecaire.prompt()
                .user(demande.texte())
                .tools(outils)                 // Claude voit les trois outils, et choisit
                .call()
                .content());
    }
}
