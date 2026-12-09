package fr.exemple.bibliotheque.api.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "bibliotheque.grpc.port=0")
@AutoConfigureMockMvc
class ContratOpenApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void leGroupeV1PorteLesTroisOperations() throws Exception {
        mvc.perform(get("/v3/api-docs/v1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value("3.1.0"))
                .andExpect(jsonPath("$.paths['/api/v1/livres'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/livres'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/livres/{isbn}'].get").exists())
                .andExpect(jsonPath("$.components.schemas.LivreV1.properties.annee").exists())
                .andExpect(jsonPath("$.components.schemas.LivreV1.properties.genre").doesNotExist());
    }

    @Test
    void leGroupeV2DocumenteLesNouveauxChamps() throws Exception {
        mvc.perform(get("/v3/api-docs/v2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v2/livres'].get").exists())
                .andExpect(jsonPath("$.components.schemas.EntityModelLivreV2.properties.genre").exists())
                .andExpect(jsonPath("$.components.schemas.EntityModelLivreV2.properties.disponible").exists());
    }

    @Test
    void leGroupeNegocieDedieLeCheminSansNumero() throws Exception {
        mvc.perform(get("/v3/api-docs/negocie"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/livres'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/livres']").doesNotExist());
    }
}
