package fr.exemple.bibliotheque;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/**
 * Les droits, vus de l'extérieur : 401 sans jeton, 403 pour un adhérent,
 * 200 pour le propriétaire, et la règle d'appartenance tenue par le service.
 */
@SpringBootTest(properties = "bibliotheque.aujourdhui=2026-12-01")
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, SecuriteTestConfiguration.class })
@Transactional
class SecuriteApiTest {

    @Autowired
    MockMvcTester mvc;

    static RequestPostProcessor adherent(String identifiant) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_ADHERENT"))
                .jwt(jeton -> jeton.subject(identifiant).claim("preferred_username", identifiant));
    }

    static RequestPostProcessor bibliothecaire() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_BIBLIOTHECAIRE"))
                .jwt(jeton -> jeton.subject("bibliothecaire").claim("preferred_username", "bibliothecaire"));
    }

    @Test
    void sans_jeton_401() {
        assertThat(mvc.get().uri("/livres"))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson().extractingPath("$.detail").isEqualTo("un jeton d'acces valide est necessaire");
    }

    @Test
    void un_adherent_ne_supprime_pas_un_livre_403() {
        assertThat(mvc.delete().uri("/livres/9782070360024").with(adherent("awa")))
                .hasStatus(HttpStatus.FORBIDDEN)
                .bodyJson().extractingPath("$.detail").isEqualTo("vos droits ne permettent pas cette operation");
    }

    @Test
    void un_bibliothecaire_cree_un_livre_201() {
        assertThat(mvc.post().uri("/livres").with(bibliothecaire())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus",
                         "genre": "roman", "annee": 1947}"""))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson().extractingPath("$.titre").isEqualTo("La Peste");
    }

    @Test
    void awa_voit_ses_penalites() {
        assertThat(mvc.get().uri("/emprunts/penalites/1").with(adherent("awa")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.montant").isEqualTo(0);
    }

    @Test
    void awa_voit_ses_emprunts_vides() {
        assertThat(mvc.get().uri("/emprunts/membre/1").with(adherent("awa")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.length()").isEqualTo(0);
    }

    @Test
    void koffi_voit_son_emprunt_et_sa_notification_de_retard() {
        assertThat(mvc.get().uri("/emprunts/membre/2").with(adherent("koffi")))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].isbn").isEqualTo("9782253004226");

        assertThat(mvc.get().uri("/notifications?idMembre=2").with(adherent("koffi")))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].niveau").isEqualTo("retard");
    }

    @Test
    void awa_ne_voit_pas_les_emprunts_de_koffi_403() {
        assertThat(mvc.get().uri("/emprunts/membre/2").with(adherent("awa")))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void la_fiche_d_un_livre_indique_la_disponibilite() {
        assertThat(mvc.get().uri("/livres/9782253004226").with(adherent("awa")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.disponible").isEqualTo(false);
    }

    @Test
    void awa_ne_voit_pas_les_penalites_de_koffi_403() {
        assertThat(mvc.get().uri("/emprunts/penalites/2").with(adherent("awa")))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void awa_n_emprunte_pas_pour_koffi_403() {
        assertThat(mvc.post().uri("/emprunts").with(adherent("awa"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"isbn\": \"9782070408504\", \"idMembre\": 2}"))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void awa_ne_rend_pas_le_pret_de_koffi_403() {
        assertThat(mvc.post().uri("/emprunts/1/retour").with(adherent("awa")))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void koffi_rend_son_pret() {
        assertThat(mvc.post().uri("/emprunts/1/retour").with(adherent("koffi")))
                .hasStatusOk()
                .bodyJson().extractingPath("$.retour").isEqualTo("2026-12-01");
    }

    @Test
    void un_bibliothecaire_liste_les_retards_200() {
        assertThat(mvc.get().uri("/emprunts/en-retard").with(bibliothecaire()))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].isbn").isEqualTo("9782253004226");
    }

    @Test
    void un_adherent_ne_liste_pas_les_retards_403() {
        assertThat(mvc.get().uri("/emprunts/en-retard").with(adherent("awa")))
                .hasStatus(HttpStatus.FORBIDDEN);
    }
}
