package bibliotheque.contrat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "bibliotheque-api", pactVersion = PactSpecVersion.V3)
class ClientBibliothequePact {

    @Pact(consumer = "bibliotheque-client")
    RequestResponsePact leCatalogue(PactDslWithProvider constructeur) {
        return constructeur
                .given("le catalogue contient Germinal")
                .uponReceiving("une demande du livre 111")
                .path("/livres/111")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json; charset=utf-8"))
                .body(new PactDslJsonBody()
                        .stringValue("isbn", "111")
                        .stringValue("titre", "Germinal")
                        .stringValue("auteur", "Zola")
                        .booleanValue("disponible", true))
                .given("le catalogue ne contient pas l'ISBN 999")
                .uponReceiving("une demande d'un ISBN absent")
                .path("/livres/999")
                .method("GET")
                .willRespondWith()
                .status(404)
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "leCatalogue")
    void leClientLitLeCatalogue(MockServer serveurSimule) throws Exception {
        ClientBibliotheque client = new ClientBibliotheque(serveurSimule.getUrl());

        Optional<LivreVu> germinal = client.livre("111");
        assertTrue(germinal.isPresent());
        assertEquals("Germinal", germinal.get().titre());
        assertEquals("Zola", germinal.get().auteur());
        assertTrue(germinal.get().disponible());

        assertTrue(client.livre("999").isEmpty());
    }
}
