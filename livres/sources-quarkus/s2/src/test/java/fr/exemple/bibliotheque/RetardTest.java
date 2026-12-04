package fr.exemple.bibliotheque;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class RetardTest {

    @Inject
    HorlogeDeTest horloge;

    @AfterEach
    void remettreLHorlogeALHeure() {
        horloge.remettreAZero();
    }

    @Test
    void unEmpruntGardeTropLongtempsEstEnRetardEtPenalise() {
        given().contentType(ContentType.JSON)
               .body("{\"isbn\": \"3000000000001\", \"titre\": \"Livre oublié\", \"auteur\": \"X\", \"annee\": 2001}")
          .when().post("/livres").then().statusCode(201);
        long membre = given().contentType(ContentType.JSON)
               .body("{\"nom\": \"Distrait\", \"email\": \"distrait@exemple.fr\"}")
          .when().post("/membres").then().statusCode(201)
          .extract().jsonPath().getLong("id");
        given().contentType(ContentType.JSON)
               .body("{\"isbn\": \"3000000000001\", \"idMembre\": " + membre + "}")
          .when().post("/emprunts").then().statusCode(201);

        horloge.avancerDe(25);                 // 25 jours plus tard : 4 jours de retard

        given().when().get("/emprunts/en-retard")
          .then().statusCode(200).body("titre", hasItem("Livre oublié"));
        given().when().get("/emprunts/penalites/" + membre)
          .then().statusCode(200).body("montant", equalTo(2.0f));
    }
}
