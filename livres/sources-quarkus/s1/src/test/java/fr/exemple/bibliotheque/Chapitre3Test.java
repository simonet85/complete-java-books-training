package fr.exemple.bibliotheque;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

@QuarkusTest
class Chapitre3Test {

    @Test
    void simulation() {
        given().when().get("/simulation/4").then().statusCode(200)
               .body("penalite", equalTo(2.0f))
               .body("dateRetour", equalTo(LocalDate.now().plusDays(21).toString()));
    }
}
