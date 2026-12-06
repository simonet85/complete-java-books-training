package fr.exemple.assistant.bibliothecaire;

import fr.exemple.assistant.outils.OutilsCatalogue;
import fr.exemple.assistant.question.Demande;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Chapitre 8 : tout ensemble. Le catalogue par les outils, le règlement par le RAG, et la mémoire. */
@RestController
public class BibliothecaireController {

    private final ChatClient bibliothecaire;

    BibliothecaireController(ChatClient bibliothecaire, OutilsCatalogue outils, ChatMemory memoire,
                             VectorStore reglement) {
        this.bibliothecaire = bibliothecaire.mutate()
                .defaultTools(outils)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memoire).build(),
                        QuestionAnswerAdvisor.builder(reglement)
                                .searchRequest(SearchRequest.builder().topK(3).build())
                                .build())
                .build();
    }

    public record Reponse(String texte) { }

    @PostMapping("/bibliothecaire/{conversation}")
    public Reponse parler(@PathVariable String conversation, @Valid @RequestBody Demande demande) {
        return new Reponse(bibliothecaire.prompt()
                .user(demande.texte())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversation))
                .call()
                .content());
    }
}
