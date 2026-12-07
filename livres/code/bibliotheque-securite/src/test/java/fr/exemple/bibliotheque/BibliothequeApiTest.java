package fr.exemple.bibliotheque;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import fr.exemple.bibliotheque.emprunt.EmpruntEffectue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/**
 * L'application entière, sur un vrai Oracle : contrôleurs, service, JPA, data.sql.
 * La date du jour est fixée (1er décembre 2026) pour que les retards ne changent pas.
 * Le jeton est simulé : un bibliothécaire pour les gestes de gestion.
 */
@SpringBootTest(properties = "bibliotheque.aujourdhui=2026-12-01")
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, SecuriteTestConfiguration.class })
@Transactional
@RecordApplicationEvents
class BibliothequeApiTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    ApplicationEvents evenements;

    /** Un JWT de bibliothécaire, comme celui que Keycloak émettrait. */
    static RequestPostProcessor bibliothecaire() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_BIBLIOTHECAIRE"))
                .jwt(jeton -> jeton.subject("bibliothecaire")
                        .claim("preferred_username", "bibliothecaire"));
    }

    private MockMvcTester.MockMvcRequestBuilder emprunter(String isbn, long idMembre) {
        return mvc.post().uri("/emprunts").with(bibliothecaire())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"isbn\": \"" + isbn + "\", \"idMembre\": " + idMembre + "}");
    }

    @Test
    void emprunter_puis_rendre() {
        assertThat(emprunter("9782070360024", 1))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson().extractingPath("$.finPrevue").isEqualTo("2026-12-22");
        assertThat(evenements.stream(EmpruntEffectue.class)).hasSize(1);
    }

    @Test
    void un_livre_deja_emprunte_409() {
        assertThat(emprunter("9782253004226", 1))           // Germinal, déjà chez Koffi
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.detail").isEqualTo("Germinal est déjà emprunté");
        assertThat(evenements.stream(EmpruntEffectue.class)).isEmpty();
    }

    @Test
    void penalites_de_koffi() {
        // Germinal devait revenir le 23 novembre : 8 jours de retard au 1er décembre, à 0,50 €
        assertThat(mvc.get().uri("/emprunts/penalites/2").with(bibliothecaire()))
                .hasStatusOk()
                .bodyJson().extractingPath("$.montant").isEqualTo(4.0);
    }

    @Test
    void limite_de_trois_emprunts() {
        assertThat(emprunter("9782070360024", 1)).hasStatus(HttpStatus.CREATED);
        assertThat(emprunter("9782070408504", 1)).hasStatus(HttpStatus.CREATED);
        assertThat(emprunter("9782253096337", 1)).hasStatus(HttpStatus.CREATED);
        assertThat(emprunter("9782253009689", 1))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.detail").isEqualTo("limite de 3 emprunts atteinte");
    }
}
