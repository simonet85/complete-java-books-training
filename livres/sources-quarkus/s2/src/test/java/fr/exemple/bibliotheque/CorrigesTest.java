package fr.exemple.bibliotheque;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CorrigesTest {

    @Inject
    HorlogeDeTest horloge;

    @AfterEach
    void raz() {
        horloge.remettreAZero();
    }

    static void livre(String isbn, String titre, String auteur, String genre, int annee) {
        given().contentType(ContentType.JSON)
               .body(String.format("{\"isbn\":\"%s\",\"titre\":\"%s\",\"auteur\":\"%s\",\"genre\":\"%s\",\"annee\":%d}",
                       isbn, titre, auteur, genre, annee))
          .when().post("/livres").then().statusCode(201);
    }

    static long emprunt(String isbn, long membre) {
        return given().contentType(ContentType.JSON).body("{\"isbn\":\"" + isbn + "\",\"idMembre\":" + membre + "}")
          .when().post("/emprunts").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static long membre(String email) {
        return given().contentType(ContentType.JSON).body("{\"nom\": \"Test\", \"email\": \"" + email + "\"}")
          .when().post("/membres").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    @Test
    void chapitre3() {
        given().when().get("/exercices/penalites/30").then().statusCode(200)
               .body("standard", equalTo(15.0f)).body("etudiant", equalTo(5.0f));
        given().when().get("/exercices/demarrage").then().statusCode(200).body(equalTo("3"));
        long avant = given().when().get("/exercices/chronometre").then().extract().asString().transform(Long::parseLong);
        livre("4000000000001", "Chrono", "C", "test", 2000);
        emprunt("4000000000001", membre("c3@exemple.fr"));
        given().when().get("/exercices/chronometre").then().body(equalTo(String.valueOf(avant + 1)));
    }

    @Test
    void chapitre5() {
        given().when().get("/statistiques/genres").then().statusCode(200).body("conte", greaterThanOrEqualTo(1));
        given().contentType(ContentType.JSON).body("{\"note\": 5, \"commentaire\": \"Superbe\"}")
          .when().post("/avis/9782253004226").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{\"note\": 3}")
          .when().post("/avis/9782253004226").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{\"note\": 9}")
          .when().post("/avis/9782253004226").then().statusCode(400);
        given().when().get("/avis/9782253004226/moyenne").then().statusCode(200).body("moyenne", equalTo(4.0f));
        given().when().get("/avis/0000000000000").then().statusCode(404);
    }

    @Test
    void chapitre6() {
        livre("5000000000001", "Roman récent", "R", "roman-test", 2010);
        livre("5000000000002", "Roman ancien", "R", "roman-test", 1990);
        given().when().get("/exercices/genre/roman-test").then().statusCode(200)
               .body("[0].titre", equalTo("Roman ancien")).body("[1].titre", equalTo("Roman récent"));
        given().when().get("/exercices/auteur/R/nombre").then().body(equalTo("2"));
        given().queryParam("debut", "aw").when().get("/exercices/membres").then().body("[0].nom", equalTo("Awa Koné"));
        given().queryParam("numero", 0).queryParam("taille", 2).when().get("/catalogue").then().statusCode(200)
               .body("livres.size()", equalTo(2)).body("pages", greaterThanOrEqualTo(2));
    }

    @Test
    void chapitre7() {
        livre("6000000000001", "Prolongeable", "P", "test", 2000);
        long m7 = membre("c7@exemple.fr");
        long id = emprunt("6000000000001", m7);
        given().when().post("/exercices/prolonger/" + id).then().statusCode(200);
        given().when().post("/exercices/prolonger/" + id).then().statusCode(409)
               .body("erreur", equalTo("l'emprunt n° " + id + " a déjà été prolongé"));
        livre("6000000000002", "Oublié", "P", "test", 2000);
        long id2 = emprunt("6000000000002", m7);
        horloge.avancerDe(30);
        given().when().post("/exercices/prolonger/" + id2).then().statusCode(409)
               .body("erreur", equalTo("impossible de prolonger un emprunt en retard"));
        given().when().get("/exercices/populaires").then().statusCode(200);
        given().when().get("/exercices/historique/" + m7).then().statusCode(200).body("titre", hasItem("Prolongeable"));
    }
}
