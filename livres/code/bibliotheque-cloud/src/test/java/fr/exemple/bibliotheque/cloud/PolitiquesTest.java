package fr.exemple.bibliotheque.cloud;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PolitiquesTest {

    private JsonNode lire(String politique) throws Exception {
        return Json.MAPPER.readTree(politique);
    }

    @Test
    void roleLambdaSansEtoile() throws Exception {
        String texte = Politiques.roleLambda();
        JsonNode politique = lire(texte);
        assertEquals("2012-10-17", politique.path("Version").asText());
        assertTrue(texte.contains("s3:GetObject"));
        assertTrue(texte.contains("dynamodb:UpdateItem"));
        assertFalse(texte.contains("\"Action\": \"*\""));
        assertFalse(texte.contains("\"Resource\": \"*\""));
    }

    @Test
    void confianceReserveeALambda() throws Exception {
        JsonNode politique = lire(Politiques.confianceLambda());
        JsonNode statement = politique.path("Statement").get(0);
        assertEquals("lambda.amazonaws.com",
                statement.path("Principal").path("Service").asText());
        assertEquals("sts:AssumeRole", statement.path("Action").asText());
    }

    @Test
    void utilisateurEcritMaisNeSupprimePas() throws Exception {
        String texte = Politiques.utilisateurPublication();
        assertTrue(texte.contains("s3:PutObject"));
        assertTrue(texte.contains("\"Deny\""));
        assertTrue(texte.contains("s3:DeleteObject"));
        assertEquals(2, lire(texte).path("Statement").size());
    }

    @Test
    void ressourcesLimiteesAuxPrefixes() throws Exception {
        String texte = Politiques.roleLambda();
        assertTrue(texte.contains("bibliotheque-cloud/retours/*"));
        assertFalse(texte.contains("arn:aws:s3:::*/"));
        assertTrue(texte.contains("table/bibliotheque_emprunts"));
    }
}
