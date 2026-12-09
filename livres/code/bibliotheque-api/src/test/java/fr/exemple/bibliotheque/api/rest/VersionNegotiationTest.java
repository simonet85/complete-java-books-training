package fr.exemple.bibliotheque.api.rest;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "bibliotheque.grpc.port=0")
@AutoConfigureMockMvc
class VersionNegotiationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void sansIndicationSertLaVersion1Depreciee() throws Exception {
        mvc.perform(get("/api/livres").param("taille", "1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-API-Version", "1"))
                .andExpect(header().string("Deprecation", "true"))
                .andExpect(header().string("Sunset", "Wed, 31 Dec 2027 23:59:59 GMT"))
                .andExpect(header().string("Link", "</api/v2/livres>; rel=\"successor-version\""))
                .andExpect(jsonPath("$[0].genre").doesNotExist());
    }

    @Test
    void enteteDeVersionChoisitLaVersion2() throws Exception {
        mvc.perform(get("/api/livres").header("X-API-Version", "2").param("taille", "1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-API-Version", "2"))
                .andExpect(header().doesNotExist("Deprecation"))
                .andExpect(jsonPath("$[0].genre").value("roman"));
    }

    @Test
    void typeDeMediaChoisitLaVersion2() throws Exception {
        mvc.perform(get("/api/livres").accept("application/vnd.bibliotheque.v2+json")
                        .param("taille", "1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type",
                        containsString("application/vnd.bibliotheque.v2+json")))
                .andExpect(jsonPath("$[0].disponible").value(true));
    }

    @Test
    void refuseDeuxIndicationsContradictoires() throws Exception {
        mvc.perform(get("/api/livres")
                        .header("X-API-Version", "2")
                        .accept("application/vnd.bibliotheque.v1+json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://bibliotheque.exemple/problemes/requete-invalide"));
    }

    @Test
    void refuseUneVersionInconnue() throws Exception {
        mvc.perform(get("/api/livres").header("X-API-Version", "3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Version demandée inconnue : 3"));
    }
}
