package fr.exemple.assistant;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Avec le vrai Claude : lent, payant, et la réponse change d'une fois à l'autre. On ne vérifie donc
 * pas le texte mot pour mot, seulement ce qui doit y être. Sans clé, ces tests sont sautés.
 */
@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "ANTHROPIC_API_KEY", matches = ".+")
class ClaudeIntegrationTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void les_horaires_viennent_du_reglement() {
        assertThat(mvc.post().uri("/reglement/question").contentType(MediaType.APPLICATION_JSON)
                .content("{\"texte\": \"Quels sont vos horaires d'ouverture ?\"}"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.texte").asString()
                .containsIgnoringCase("mardi").contains("18");
    }

    @Test
    void les_recommandations_sont_des_livres_du_catalogue() {
        assertThat(mvc.post().uri("/recommandations").contentType(MediaType.APPLICATION_JSON)
                .content("{\"texte\": \"J'aime les histoires d'aventure\"}"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.livres").asArray().isNotEmpty();
    }
}
