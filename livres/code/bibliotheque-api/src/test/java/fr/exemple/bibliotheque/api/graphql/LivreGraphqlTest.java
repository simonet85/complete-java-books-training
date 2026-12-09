package fr.exemple.bibliotheque.api.graphql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.graphql.ResponseError;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureHttpGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "bibliotheque.grpc.port=0")
@AutoConfigureHttpGraphQlTester
class LivreGraphqlTest {

    @Autowired
    private HttpGraphQlTester graphQl;

    @Test
    void litUnLivreParIsbn() {
        graphQl.document("""
                        { livre(isbn: "978-2-0000-0001-3") { titre auteur annee genre disponible } }
                        """)
                .execute()
                .path("livre.titre").entity(String.class).isEqualTo("Les Jardins de l'aube")
                .path("livre.genre").entity(String.class).isEqualTo("roman")
                .path("livre.disponible").entity(Boolean.class).isEqualTo(true);
    }

    @Test
    void pagineAvecVariables() {
        graphQl.document("""
                        query Page($page: Int, $taille: Int) {
                          livres(page: $page, taille: $taille) { total pages contenu { isbn } }
                        }
                        """)
                .variable("page", 2)
                .variable("taille", 4)
                .execute()
                .path("livres.total").entity(Integer.class).isEqualTo(60)
                .path("livres.pages").entity(Integer.class).isEqualTo(15)
                .path("livres.contenu").entityList(Object.class).hasSize(4);
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void ajouteUnLivreParMutation() {
        graphQl.document("""
                        mutation Ajout($input: LivreInput!) {
                          ajouterLivre(input: $input) { isbn titre genre }
                        }
                        """)
                .variable("input", java.util.Map.of("isbn", "978-2-9999-0042-9",
                        "titre", "GraphQL en pratique", "auteur", "Test",
                        "annee", 2026, "genre", "informatique"))
                .execute()
                .path("ajouterLivre.titre").entity(String.class).isEqualTo("GraphQL en pratique");
    }

    @Test
    void rendUneErreurStructureePourUnIsbnInconnu() {
        graphQl.document("{ livre(isbn: \"inconnu\") { titre } }")
                .execute()
                .errors()
                .satisfy(erreurs -> {
                    assertEquals(1, erreurs.size());
                    ResponseError erreur = erreurs.get(0);
                    assertEquals("LIVRE_INTROUVABLE", erreur.getExtensions().get("code"));
                    assertTrue(erreur.getMessage().contains("inconnu"));
                });
    }
}
