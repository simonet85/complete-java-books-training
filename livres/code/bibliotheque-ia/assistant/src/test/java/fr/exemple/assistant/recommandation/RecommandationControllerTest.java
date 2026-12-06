package fr.exemple.assistant.recommandation;

import static org.assertj.core.api.Assertions.assertThat;

import fr.exemple.assistant.catalogue.Catalogue;
import fr.exemple.assistant.question.Demande;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.io.ClassPathResource;

/**
 * Sans Claude : un faux modèle (une lambda) rend toujours la même réponse. Le test est rapide,
 * gratuit, et donne toujours le même résultat ; il vérifie NOTRE code, pas le modèle.
 */
class RecommandationControllerTest {

    private final List<Prompt> recus = new ArrayList<>();

    // le faux modèle recommande un livre du catalogue, et un livre inventé
    private final ChatModel fauxModele = prompt -> {
        recus.add(prompt);
        return new ChatResponse(List.of(new Generation(new AssistantMessage("""
                {"livres": [
                  {"isbn": "9782070408504", "titre": "Candide", "raison": "un conte de voyage"},
                  {"isbn": "9780000000000", "titre": "Le Livre inventé", "raison": "n'existe pas"}
                ]}"""))));
    };

    private final RecommandationController controleur = new RecommandationController(
            ChatClient.builder(fauxModele).build(), new Catalogue(),
            new ClassPathResource("prompts/recommandation.st"));

    @Test
    void un_livre_invente_est_ecarte() {
        Conseil conseil = controleur.recommander(new Demande("J'aime les voyages"));

        assertThat(conseil.livres()).extracting(Conseil.Recommandation::titre).containsExactly("Candide");
    }

    @Test
    void le_prompt_contient_le_catalogue_et_le_gout_du_lecteur() {
        controleur.recommander(new Demande("J'aime les voyages"));

        String envoye = recus.get(0).getContents();
        assertThat(envoye).contains("9782253010692 | Vingt mille lieues sous les mers")
                .contains("« J'aime les voyages »");
    }
}
