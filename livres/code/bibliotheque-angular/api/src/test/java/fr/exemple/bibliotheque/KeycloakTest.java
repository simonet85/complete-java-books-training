package fr.exemple.bibliotheque;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/**
 * Le test de bout en bout : un vrai Keycloak, dans un conteneur, importe le realm,
 * délivre de vrais jetons signés, et l'API les valide contre son JWKS.
 * Plus lent que les tests à jeton simulé, mais il vérifie la configuration réelle.
 */
@SpringBootTest(properties = "bibliotheque.aujourdhui=2026-12-01")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class KeycloakTest {

    static final GenericContainer<?> KEYCLOAK =
            new GenericContainer<>(DockerImageName.parse("quay.io/keycloak/keycloak:26.4.0"))
                    .withExposedPorts(8080)
                    .withCommand("start-dev", "--import-realm")
                    .withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", "admin")
                    .withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", "admin")
                    .withCopyFileToContainer(
                            MountableFile.forClasspathResource("keycloak/realm-bibliotheque.json"),
                            "/opt/keycloak/data/import/realm-bibliotheque.json")
                    .waitingFor(Wait.forHttp("/realms/bibliotheque/.well-known/openid-configuration")
                            .forPort(8080)
                            .withStartupTimeout(Duration.ofMinutes(3)));

    static {
        KEYCLOAK.start();
    }

    @AfterAll
    static void arreter() {
        KEYCLOAK.stop();
    }

    @DynamicPropertySource
    static void fournisseur(DynamicPropertyRegistry proprietes) {
        proprietes.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", KeycloakTest::url);
    }

    static String url() {
        return "http://localhost:" + KEYCLOAK.getMappedPort(8080) + "/realms/bibliotheque";
    }

    @Autowired
    MockMvcTester mvc;

    /** Le vrai échange « mot de passe » de OAuth2, comme le ferait un client. */
    private String jeton(String utilisateur) {
        MultiValueMap<String, String> formulaire = new LinkedMultiValueMap<>();
        formulaire.add("grant_type", "password");
        formulaire.add("client_id", "bibliotheque-api");
        formulaire.add("username", utilisateur);
        formulaire.add("password", utilisateur);
        formulaire.add("scope", "openid");

        Map<String, Object> reponse = RestClient.create().post()
                .uri(url() + "/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formulaire)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() { });
        assertThat(reponse.keySet()).contains("access_token");
        return (String) reponse.get("access_token");
    }

    @Test
    void un_jeton_reel_ouvre_l_api() {
        assertThat(mvc.get().uri("/livres")
                .header("Authorization", "Bearer " + jeton("awa")))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].titre").isEqualTo("Candide");
    }

    @Test
    void un_bibliothecaire_reel_cree_un_livre() {
        assertThat(mvc.post().uri("/livres")
                .header("Authorization", "Bearer " + jeton("bibliothecaire"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"isbn": "9782070371008", "titre": "La Peste", "auteur": "Albert Camus",
                         "genre": "roman", "annee": 1947}"""))
                .hasStatus(HttpStatus.CREATED);
    }

    @Test
    void sans_jeton_401_meme_avec_keycloak() {
        assertThat(mvc.get().uri("/livres")).hasStatus(HttpStatus.UNAUTHORIZED);
    }
}
