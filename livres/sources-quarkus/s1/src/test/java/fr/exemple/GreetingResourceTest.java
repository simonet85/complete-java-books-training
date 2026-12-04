package fr.exemple;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class GreetingResourceTest {

    @Test
    void accueilConfigurable() {
        given().when().get("/hello").then().statusCode(200).body(is("Bienvenue à la bibliothèque"));
    }

    @Test
    void bonjourAvecUnNom() {
        given().when().get("/hello/Awa").then().statusCode(200).body(is("Bonjour Awa !"));
    }

    @Test
    void lesVisitesSontComptees() {
        long avant = given().when().get("/accueil").then().statusCode(200)
                .extract().jsonPath().getLong("visites");
        given().when().get("/accueil").then().statusCode(200).body("visites", is((int) (avant + 1)));
    }
}
