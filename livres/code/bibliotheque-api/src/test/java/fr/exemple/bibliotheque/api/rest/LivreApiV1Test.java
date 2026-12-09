package fr.exemple.bibliotheque.api.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "bibliotheque.grpc.port=0")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LivreApiV1Test {

    @Autowired
    private MockMvc mvc;

    @Test
    void listeDeuxLivresSansMetadonnees() throws Exception {
        mvc.perform(get("/api/v1/livres").param("taille", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].isbn").value("978-2-0000-0001-3"))
                .andExpect(jsonPath("$[0].titre").value("Les Jardins de l'aube"));
    }

    @Test
    void rendUnProblemeRfc9457PourUnIsbnInconnu() throws Exception {
        mvc.perform(get("/api/v1/livres/inconnu"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .andExpect(jsonPath("$.type").value("https://bibliotheque.exemple/problemes/livre-introuvable"))
                .andExpect(jsonPath("$.title").value("Livre introuvable"))
                .andExpect(jsonPath("$.instance").value("/api/v1/livres/inconnu"));
    }

    @Test
    void refuseUnCorpsInvalideAvecLesChampsFautifs() throws Exception {
        mvc.perform(post("/api/v1/livres").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"x","titre":"","auteur":"A","annee":1800,"genre":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://bibliotheque.exemple/problemes/corps-invalide"))
                .andExpect(jsonPath("$.erreurs", hasSize(4)));
    }

    @Test
    void creeUnLivreAvecLocation() throws Exception {
        mvc.perform(post("/api/v1/livres").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"978-2-9999-0002-4","titre":"Créé","auteur":"Test",
                                 "annee":2026,"genre":"essai"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/livres/978-2-9999-0002-4")))
                .andExpect(jsonPath("$.titre").value("Créé"));
    }

    @Test
    void refuseUnTypeDeContenuNonSupporte() throws Exception {
        mvc.perform(post("/api/v1/livres").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void refuseUnParametreDePaginationInvalide() throws Exception {
        mvc.perform(get("/api/v1/livres").param("taille", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://bibliotheque.exemple/problemes/parametre-invalide"));
    }
}
