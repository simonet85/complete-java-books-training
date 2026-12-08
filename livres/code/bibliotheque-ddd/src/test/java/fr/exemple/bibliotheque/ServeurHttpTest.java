package fr.exemple.bibliotheque;

import fr.exemple.bibliotheque.adaptateurs.http.ServeurHttpBibliotheque;
import fr.exemple.bibliotheque.adaptateurs.memoire.BusEvenementsEnMemoire;
import fr.exemple.bibliotheque.adaptateurs.memoire.HorlogeReglable;
import fr.exemple.bibliotheque.configuration.Assemblage;
import fr.exemple.bibliotheque.configuration.Bibliotheque;
import fr.exemple.bibliotheque.domaine.livre.Isbn;
import fr.exemple.bibliotheque.domaine.livre.Livre;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServeurHttpTest {

    private static final Isbn PETIT_PRINCE = Isbn.de("978-2-1234-5678-9");

    private Bibliotheque b;
    private HorlogeReglable horloge;
    private ServeurHttpBibliotheque serveur;
    private HttpClient client;
    private String base;

    @BeforeEach
    void preparer() throws Exception {
        horloge = new HorlogeReglable(LocalDate.of(2026, 12, 7));
        b = Assemblage.memoire(horloge, new BusEvenementsEnMemoire());
        b.livres().enregistrer(new Livre(PETIT_PRINCE, "Le Petit Prince", "Saint-Exupéry", "jeunesse", 1));
        serveur = new ServeurHttpBibliotheque(b.inscrire(), b.emprunter(), b.rendre(),
                b.consulter(), b.horloge(), 0);
        serveur.demarrer();
        client = HttpClient.newHttpClient();
        base = "http://127.0.0.1:" + serveur.port();
    }

    @AfterEach
    void fermer() {
        serveur.close();
        b.close();
    }

    private HttpResponse<String> poster(String chemin, String json) throws Exception {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(base + chemin))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(requete, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> lire(String chemin) throws Exception {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(base + chemin)).GET().build();
        return client.send(requete, HttpResponse.BodyHandlers.ofString());
    }

    private void inscrire(String id) throws Exception {
        HttpResponse<String> r = poster("/adherents", "{\"id\":\"" + id
                + "\",\"nom\":\"Alice Martin\",\"email\":\"alice@exemple.fr\",\"formule\":\"STANDARD\"}");
        assertEquals(201, r.statusCode(), r.body());
    }

    private HttpResponse<String> emprunter(String adherent) throws Exception {
        return poster("/emprunts", "{\"isbn\":\"978-2-1234-5678-9\",\"adherent\":\"" + adherent + "\"}");
    }

    @Test
    void inscriptionEmpruntEtDisponibiliteEnJson() throws Exception {
        inscrire("A-001");
        HttpResponse<String> emprunt = emprunter("A-001");
        assertEquals(201, emprunt.statusCode());
        assertTrue(emprunt.body().contains("\"id\":\"E-1\""));
        assertTrue(emprunt.body().contains("\"debut\":\"2026-12-07\""));

        HttpResponse<String> dispo = lire("/livres/978-2-1234-5678-9/disponibilite");
        assertEquals(200, dispo.statusCode());
        assertTrue(dispo.body().contains("\"disponibles\":0"));
    }

    @Test
    void unSecondEmpruntIndisponibleRenvoie409() throws Exception {
        inscrire("A-001");
        inscrire("A-002");
        assertEquals(201, emprunter("A-001").statusCode());
        HttpResponse<String> refus = emprunter("A-002");
        assertEquals(409, refus.statusCode());
        assertTrue(refus.body().contains("INDISPONIBLE"));
    }

    @Test
    void retourPuisPenalites() throws Exception {
        inscrire("A-001");
        assertEquals(201, emprunter("A-001").statusCode());
        horloge.regler(LocalDate.of(2026, 12, 29));

        HttpResponse<String> retour = poster("/emprunts/E-1/retour", "{}");
        assertEquals(200, retour.statusCode());
        assertTrue(retour.body().contains("\"retour\":\"2026-12-29\""));

        HttpResponse<String> penalites = lire("/adherents/A-001/penalites?date=2026-12-29");
        assertEquals(200, penalites.statusCode());
        assertTrue(penalites.body().contains("\"total\":0.5"), penalites.body());
    }

    @Test
    void uneRouteInconnueRenvoie404() throws Exception {
        assertEquals(404, lire("/inconnu").statusCode());
    }
}
