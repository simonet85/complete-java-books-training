package fr.exemple.assistant.question;

import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Chapitre 1 : une question, une réponse, et ce qu'elle a coûté. */
@RestController
public class QuestionController {

    private final ChatClient bibliothecaire;
    private final ChatClient sansConsigne;

    QuestionController(ChatClient bibliothecaire, ChatClient.Builder builder) {
        this.bibliothecaire = bibliothecaire;
        this.sansConsigne = builder.build();         // le même modèle, sans message système
    }

    public record Reponse(String texte, String modele, Integer jetonsEntree, Integer jetonsSortie) { }

    @PostMapping("/question")
    public Reponse question(@Valid @RequestBody Demande demande) {
        return repondre(bibliothecaire, demande);
    }

    @PostMapping("/question/sans-consigne")
    public Reponse sansConsigne(@Valid @RequestBody Demande demande) {
        return repondre(sansConsigne, demande);
    }

    private static Reponse repondre(ChatClient client, Demande demande) {
        ChatResponse reponse = client.prompt().user(demande.texte()).call().chatResponse();
        Usage usage = reponse.getMetadata().getUsage();
        return new Reponse(reponse.getResult().getOutput().getText(), reponse.getMetadata().getModel(),
                usage.getPromptTokens(), usage.getCompletionTokens());
    }
}
