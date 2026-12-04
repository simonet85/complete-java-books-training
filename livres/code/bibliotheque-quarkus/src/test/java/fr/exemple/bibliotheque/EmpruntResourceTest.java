package fr.exemple.bibliotheque;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

@QuarkusTest
class EmpruntResourceTest {

    /** Crée un livre neuf par l'API et renvoie son ISBN. */
    private static String nouveauLivre(String isbn, String titre) {
        given().contentType(ContentType.JSON)
               .body(new LivreJson(isbn, titre, "Auteur de test", "test", 2020))
          .when().post("/livres")
          .then().statusCode(201);
        return isbn;
    }

    /** Inscrit un membre neuf par l'API et renvoie son numéro. */
    private static long nouveauMembre(String email) {
        return given().contentType(ContentType.JSON)
                      .body("{\"nom\": \"Membre de test\", \"email\": \"" + email + "\"}")
                 .when().post("/membres")
                 .then().statusCode(201)
                 .extract().jsonPath().getLong("id");
    }

    private static io.restassured.response.ValidatableResponse emprunter(String isbn, long idMembre) {
        return given().contentType(ContentType.JSON)
                      .body("{\"isbn\": \"" + isbn + "\", \"idMembre\": " + idMembre + "}")
                 .when().post("/emprunts")
                 .then();
    }

    @Test
    void emprunterUnLivreDisponible() {
        String isbn = nouveauLivre("1000000000001", "Livre A");
        emprunter(isbn, 1)
            .statusCode(201)
            .body("titre", equalTo("Livre A"))
            .body("debut", equalTo(LocalDate.now().toString()))
            .body("finPrevue", equalTo(LocalDate.now().plusDays(21).toString()))
            .body("retour", nullValue());
    }

    @Test
    void unLivreDejaEmprunteDonne409() {
        String isbn = nouveauLivre("1000000000002", "Livre B");
        emprunter(isbn, 1).statusCode(201);
        emprunter(isbn, 2)
            .statusCode(409)
            .body("erreur", equalTo("Livre B est déjà emprunté"));
    }

    @Test
    void rendreLibereLeLivre() {
        String isbn = nouveauLivre("1000000000003", "Livre C");
        long idEmprunt = emprunter(isbn, 1).statusCode(201).extract().jsonPath().getLong("id");

        given().when().post("/emprunts/" + idEmprunt + "/retour")
          .then().statusCode(200).body("retour", notNullValue());
        given().when().post("/emprunts/" + idEmprunt + "/retour")
          .then().statusCode(409);                       // déjà rendu
        emprunter(isbn, 2).statusCode(201);              // de nouveau disponible
    }

    @Test
    void unMembreEstLimiteATroisEmprunts() {
        long membre = nouveauMembre("limite@exemple.fr");
        emprunter(nouveauLivre("1000000000011", "L1"), membre).statusCode(201);
        emprunter(nouveauLivre("1000000000012", "L2"), membre).statusCode(201);
        emprunter(nouveauLivre("1000000000013", "L3"), membre).statusCode(201);
        emprunter(nouveauLivre("1000000000014", "L4"), membre)
            .statusCode(409)
            .body("erreur", equalTo("limite de 3 emprunts atteinte"));
    }

    @Test
    void unMembreInconnuDonne404() {
        emprunter("9782070360024", 999).statusCode(404);
    }

    @Test
    void pasDePenalitesSansRetard() {
        long membre = nouveauMembre("sage@exemple.fr");
        emprunter(nouveauLivre("1000000000021", "L5"), membre).statusCode(201);
        given().when().get("/emprunts/penalites/" + membre)
          .then().statusCode(200).body("montant", equalTo(0.0f));
    }

    record LivreJson(String isbn, String titre, String auteur, String genre, int annee) { }
}
