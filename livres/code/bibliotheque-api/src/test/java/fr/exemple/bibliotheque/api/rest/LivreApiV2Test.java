package fr.exemple.bibliotheque.api.rest;

import static org.hamcrest.Matchers.hasSize;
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
class LivreApiV2Test {

    @Autowired
    private MockMvc mvc;

    @Test
    void exposeUneCollectionHalAvecSesLiens() throws Exception {
        mvc.perform(get("/api/v2/livres").param("taille", "3").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.livres", hasSize(3)))
                .andExpect(jsonPath("$._embedded.livres[0]._links.self.href")
                        .value("/api/v2/livres/978-2-0000-0004-4"))
                .andExpect(jsonPath("$._links.self.href").value("/api/v2/livres?page=1&taille=3"))
                .andExpect(jsonPath("$._links.prev.href").value("/api/v2/livres?page=0&taille=3"))
                .andExpect(jsonPath("$._links.next.href").value("/api/v2/livres?page=2&taille=3"))
                .andExpect(jsonPath("$.page.totalElements").value(60))
                .andExpect(jsonPath("$.page.totalPages").value(20));
    }

    @Test
    void exposeLeGenreEtLaDisponibilite() throws Exception {
        mvc.perform(get("/api/v2/livres/978-2-0000-0001-3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genre").value("roman"))
                .andExpect(jsonPath("$.disponible").value(true))
                .andExpect(jsonPath("$._links.self.href").value("/api/v2/livres/978-2-0000-0001-3"))
                .andExpect(jsonPath("$._links['meme-genre'].href").value("/api/v2/livres?genre=roman"));
    }

    @Test
    void filtreParGenreDansLaCollection() throws Exception {
        mvc.perform(get("/api/v2/livres").param("genre", "roman").param("taille", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(12));
    }
}
