package fr.exemple.bibliotheque.bases;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequeteElasticTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void la_recherche_pondere_le_titre_et_demande_le_total_exact() throws Exception {
        JsonNode racine = mapper.readTree(RequeteElastic.recherche(mapper, "mer nuit", 5));
        assertEquals(5, racine.path("size").asInt());
        assertTrue(racine.path("track_total_hits").asBoolean());
        JsonNode multi = racine.path("query").path("multi_match");
        assertEquals("mer nuit", multi.path("query").asText());
        assertEquals("titre^2", multi.path("fields").get(0).asText());
        assertEquals("resume", multi.path("fields").get(1).asText());
        assertEquals("and", multi.path("operator").asText());
        assertTrue(racine.has("highlight"));
    }

    @Test
    void les_agregations_comptent_les_genres_et_resument_les_annees() throws Exception {
        JsonNode racine = mapper.readTree(RequeteElastic.agregation(mapper));
        assertEquals(0, racine.path("size").asInt());
        assertEquals("genre", racine.path("aggs").path("par_genre").path("terms").path("field").asText());
        assertEquals("annee", racine.path("aggs").path("annees").path("stats").path("field").asText());
    }

    @Test
    void la_recherche_apres_trie_par_score_puis_isbn() throws Exception {
        JsonNode racine = mapper.readTree(
                RequeteElastic.apres(mapper, "mer", 5, new Object[]{11.5, "9780000000042"}));
        assertEquals(2, racine.path("search_after").size());
        assertEquals(11.5, racine.path("search_after").get(0).asDouble());
        assertEquals("9780000000042", racine.path("search_after").get(1).asText());
        assertEquals("asc", racine.path("sort").get(1).path("isbn").path("order").asText());
    }
}
