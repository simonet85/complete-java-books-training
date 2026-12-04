package fr.exemple.bibliotheque;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
class Chapitre2Test {

    static final String GERMINAL = """
            {"isbn": "9782253004226", "titre": "Germinal", "auteur": "Émile Zola", "genre": "roman", "annee": 1885}
            """;

    @Test
    void cycleCompletDUnLivre() {
        given().contentType(ContentType.JSON).body(GERMINAL).when().post("/livres").then().statusCode(201);
        given().when().get("/livres/9782253004226").then().statusCode(200).body("auteur", equalTo("Émile Zola"));
        given().contentType(ContentType.JSON).body(GERMINAL).when().post("/livres").then().statusCode(409);
        given().queryParam("genre", "roman").when().get("/livres").then().statusCode(200).body("size()", equalTo(1));
        given().when().get("/livres/nombre").then().statusCode(200).body("nombre", equalTo(1));
        given().contentType(ContentType.JSON).body(GERMINAL.replace("Germinal", "Germinal (poche)"))
               .when().put("/livres/9782253004226").then().statusCode(200).body("titre", equalTo("Germinal (poche)"));
        given().when().delete("/livres/9782253004226").then().statusCode(204);
        given().when().get("/livres/9782253004226").then().statusCode(404)
               .body("erreur", equalTo("aucun livre avec l'ISBN 9782253004226"));
    }

    @Test
    void validation() {
        given().contentType(ContentType.JSON).body("{\"isbn\": \"12\", \"titre\": \"\", \"auteur\": \"X\", \"annee\": -3}")
               .when().post("/livres").then().statusCode(400);
    }

    @Test
    void membres() {
        long id = given().contentType(ContentType.JSON).body("{\"nom\": \"Awa\", \"email\": \"awa@exemple.fr\"}")
                .when().post("/membres").then().statusCode(201).extract().jsonPath().getLong("id");
        given().when().get("/membres/" + id).then().statusCode(200).body("nom", equalTo("Awa"));
        given().contentType(ContentType.JSON).body("{\"nom\": \"Awa\", \"email\": \"pas-un-email\"}")
                .when().post("/membres").then().statusCode(400);
        given().when().get("/membres/999").then().statusCode(404);
    }
}
