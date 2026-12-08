package fr.exemple.resilience;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Le client HTTP des adhérents. Les deux délais sont explicites : une panne ne doit jamais
 * immobiliser un fil indéfiniment.
 */
public final class ClientAdherentsHttp implements Adherents {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpClient http;
    private final String base;
    private final Duration delaiReponse;

    public ClientAdherentsHttp(String base, Duration delaiConnexion, Duration delaiReponse) {
        this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        this.delaiReponse = delaiReponse;
        this.http = HttpClient.newBuilder()
                .connectTimeout(delaiConnexion)
                .build();
    }

    public ClientAdherentsHttp(int port) {
        this("http://127.0.0.1:" + port, Duration.ofMillis(300), Duration.ofSeconds(2));
    }

    @Override
    public Adherent chercher(String id) throws Exception {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(base + "/adherents/" + id))
                .timeout(delaiReponse)
                .GET()
                .build();
        HttpResponse<String> reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
        if (reponse.statusCode() == 404) {
            throw new IntrouvableException(id);
        }
        if (reponse.statusCode() >= 300) {
            throw new IndisponibleException("HTTP " + reponse.statusCode() + " pour " + id);
        }
        return JSON.readValue(reponse.body(), Adherent.class);
    }
}
