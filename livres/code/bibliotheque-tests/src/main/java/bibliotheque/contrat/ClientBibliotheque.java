package bibliotheque.contrat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** Le client minimal qui consomme le service HTTP de la bibliothèque. */
public class ClientBibliotheque {

    private final String base;
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    public ClientBibliotheque(String baseUrl) {
        this.base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public Optional<LivreVu> livre(String isbn) throws IOException, InterruptedException {
        String chemin = URLEncoder.encode(isbn, StandardCharsets.UTF_8);
        HttpRequest requete = HttpRequest.newBuilder(URI.create(base + "/livres/" + chemin))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
        if (reponse.statusCode() == 404) {
            return Optional.empty();
        }
        if (reponse.statusCode() != 200) {
            throw new IOException("HTTP " + reponse.statusCode() + " pour l'ISBN " + isbn);
        }
        return Optional.of(json.readValue(reponse.body(), LivreVu.class));
    }
}
