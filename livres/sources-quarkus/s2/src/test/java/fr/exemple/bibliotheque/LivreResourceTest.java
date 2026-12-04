package fr.exemple.bibliotheque;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest                       // démarre l'application (et PostgreSQL via Dev Services)
class LivreResourceTest {

    @Test
    void listerRenvoieLesLivresDeDemonstration() {
        given()
          .when().get("/livres")
          .then()
             .statusCode(200)
             .body("titre", hasItem("Germinal"));
    }

    @Test
    void filtrerParAuteur() {
        given().queryParam("auteur", "Voltaire")
          .when().get("/livres")
          .then()
             .statusCode(200)
             .body("size()", equalTo(1))
             .body("[0].titre", equalTo("Candide"));
    }

    @Test
    void creerPuisRelireUnLivre() {
        String json = """
                {"isbn": "9782070413119", "titre": "Le Petit Prince",
                 "auteur": "Antoine de Saint-Exupéry", "genre": "conte", "annee": 1943}
                """;
        given().contentType(ContentType.JSON).body(json)
          .when().post("/livres")
          .then()
             .statusCode(201)
             .header("Location", endsWith("/livres/9782070413119"));
        given()
          .when().get("/livres/9782070413119")
          .then()
             .statusCode(200)
             .body("titre", equalTo("Le Petit Prince"));
    }

    @Test
    void unLivreInvalideEstRefuseAvec400() {
        String json = """
                {"isbn": "123", "titre": "", "auteur": "Anonyme", "annee": 2000}
                """;
        given().contentType(ContentType.JSON).body(json)
          .when().post("/livres")
          .then()
             .statusCode(400);
    }

    @Test
    void unIsbnInconnuDonne404() {
        given()
          .when().get("/livres/0000000000000")
          .then()
             .statusCode(404)
             .body("erreur", equalTo("aucun livre avec l'ISBN 0000000000000"));
    }

    @Test
    void unIsbnEnDoubleDonne409() {
        String json = """
                {"isbn": "9782253004226", "titre": "Germinal (bis)", "auteur": "Émile Zola", "annee": 1885}
                """;
        given().contentType(ContentType.JSON).body(json)
          .when().post("/livres")
          .then()
             .statusCode(409);
    }
}
