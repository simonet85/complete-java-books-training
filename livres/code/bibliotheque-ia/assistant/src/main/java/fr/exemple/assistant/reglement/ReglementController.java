package fr.exemple.assistant.reglement;

import fr.exemple.assistant.question.Demande;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReglementController {

    private final ChatClient bibliothecaire;
    private final VectorStore base;
    private final EmbeddingModel embeddings;
    private final QuestionAnswerAdvisor rag;

    ReglementController(ChatClient bibliothecaire, VectorStore base, EmbeddingModel embeddings) {
        this.bibliothecaire = bibliothecaire;
        this.base = base;
        this.embeddings = embeddings;
        // avant chaque appel : chercher les 3 articles les plus proches et les joindre à la question
        this.rag = QuestionAnswerAdvisor.builder(base)
                .searchRequest(SearchRequest.builder().topK(3).build())
                .build();
    }

    public record Passage(String article, double score) { }

    public record Comparaison(String a, String b, int dimensions, double similarite) { }

    public record Reponse(String texte) { }

    public record DeuxTextes(String a, String b) { }

    /** Les articles les plus proches d'une question, avec leur score (sans appeler Claude). */
    @PostMapping("/reglement/recherche")
    public List<Passage> rechercher(@Valid @RequestBody Demande demande) {
        return base.similaritySearch(SearchRequest.builder().query(demande.texte()).topK(3).build()).stream()
                .map(d -> new Passage((String) d.getMetadata().get("article"), arrondir(d.getScore())))
                .toList();
    }

    /** La question, augmentée des articles trouvés (RAG). */
    @PostMapping("/reglement/question")
    public Reponse question(@Valid @RequestBody Demande demande) {
        return new Reponse(bibliothecaire.prompt().user(demande.texte()).advisors(rag).call().content());
    }

    /** La similarité cosinus entre deux textes : 1 = même sens, 0 = rien à voir. */
    @PostMapping("/similarite")
    public Comparaison comparer(@RequestBody DeuxTextes textes) {
        float[] a = embeddings.embed(textes.a());
        float[] b = embeddings.embed(textes.b());
        double produit = 0, normeA = 0, normeB = 0;
        for (int i = 0; i < a.length; i++) {
            produit += a[i] * b[i];
            normeA += a[i] * a[i];
            normeB += b[i] * b[i];
        }
        return new Comparaison(textes.a(), textes.b(), a.length,
                arrondir(produit / (Math.sqrt(normeA) * Math.sqrt(normeB))));
    }

    private static double arrondir(Double x) {
        return Math.round(x * 1000) / 1000.0;
    }
}
