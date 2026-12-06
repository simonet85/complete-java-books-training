package fr.exemple.assistant.conversation;

import fr.exemple.assistant.question.Demande;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Chapitre 5 : Claude ne se souvient de rien d'une requête à l'autre. Le conseiller (advisor)
 * de mémoire ajoute à chaque requête les messages précédents de la même conversation.
 */
@RestController
public class ConversationController {

    private final ChatClient bibliothecaire;
    private final MessageChatMemoryAdvisor memoire;

    ConversationController(ChatClient bibliothecaire, ChatMemory memoire) {
        this.bibliothecaire = bibliothecaire;
        this.memoire = MessageChatMemoryAdvisor.builder(memoire).build();
    }

    public record Reponse(String conversation, String texte) { }

    @PostMapping("/conversations/{id}")
    public Reponse continuer(@PathVariable String id, @Valid @RequestBody Demande demande) {
        String texte = bibliothecaire.prompt()
                .user(demande.texte())
                .advisors(memoire)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                .call()
                .content();
        return new Reponse(id, texte);
    }

    /** Sans mémoire, pour comparer. */
    @PostMapping("/conversations/sans-memoire")
    public Reponse sansMemoire(@Valid @RequestBody Demande demande) {
        return new Reponse("-", bibliothecaire.prompt().user(demande.texte()).call().content());
    }
}
