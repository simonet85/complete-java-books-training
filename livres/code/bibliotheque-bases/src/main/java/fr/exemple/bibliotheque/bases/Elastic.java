package fr.exemple.bibliotheque.bases;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/** L'index de recherche : Elasticsearch, interroge en HTTP et JSON. */
public final class Elastic {

    public static final String INDEX = "livres";

    private static final String MAPPING = """
            {
              "settings": {
                "number_of_shards": 1,
                "number_of_replicas": 0,
                "analysis": { "analyzer": { "francais": { "type": "french" } } }
              },
              "mappings": {
                "properties": {
                  "isbn":       { "type": "keyword" },
                  "titre":      { "type": "text", "analyzer": "francais",
                                  "fields": { "keyword": { "type": "keyword" } } },
                  "auteur":     { "type": "keyword" },
                  "genre":      { "type": "keyword" },
                  "annee":      { "type": "integer" },
                  "disponible": { "type": "boolean" },
                  "resume":     { "type": "text", "analyzer": "francais" },
                  "emprunts":   { "type": "integer" },
                  "creeLe":     { "type": "date" }
                }
              }
            }
            """;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String base;

    public Elastic() {
        this.base = Config.elastic();
    }

    public ObjectMapper mapper() {
        return mapper;
    }

    public void recreerIndex() throws IOException, InterruptedException {
        try {
            envoyer("DELETE", "/" + INDEX, null);
        } catch (IllegalStateException e) {
            // l'index n'existait pas : c'est le cas normal au premier chargement
        }
        envoyer("PUT", "/" + INDEX, MAPPING);
    }

    public String mapping() throws IOException, InterruptedException {
        return envoyer("GET", "/" + INDEX + "/_mapping", null);
    }

    public String analyser(String texte) throws IOException, InterruptedException {
        ObjectNode corps = mapper.createObjectNode();
        corps.put("analyzer", "french");
        corps.put("text", texte);
        return envoyer("POST", "/" + INDEX + "/_analyze", mapper.writeValueAsString(corps));
    }

    public long indexer(Postgres postgres, int tailleLot) throws Exception {
        long total = 0;
        String dernier = "";
        while (true) {
            List<Livre> lot = postgres.apres(dernier, tailleLot);
            if (lot.isEmpty()) {
                break;
            }
            String corps = corpsBulk(lot);
            String reponse = envoyer("POST", "/_bulk", corps);
            JsonNode racine = mapper.readTree(reponse);
            if (racine.path("errors").asBoolean(false)) {
                throw new IllegalStateException("indexation en erreur : " + premiereErreur(racine));
            }
            total += lot.size();
            dernier = lot.get(lot.size() - 1).isbn();
        }
        envoyer("POST", "/" + INDEX + "/_refresh", null);
        return total;
    }

    private String corpsBulk(List<Livre> lot) throws Exception {
        StringBuilder sb = new StringBuilder(lot.size() * 400);
        for (Livre livre : lot) {
            sb.append("{\"index\":{\"_index\":\"").append(INDEX)
              .append("\",\"_id\":\"").append(livre.isbn()).append("\"}}\n");
            sb.append(livre.versJson(mapper)).append('\n');
        }
        return sb.toString();
    }

    private static String premiereErreur(JsonNode racine) {
        for (JsonNode item : racine.path("items")) {
            JsonNode erreur = item.path("index").path("error");
            if (!erreur.isMissingNode()) {
                return erreur.toString();
            }
        }
        return "inconnue";
    }

    public long compter() throws IOException, InterruptedException {
        String reponse = envoyer("GET", "/" + INDEX + "/_count", null);
        return mapper.readTree(reponse).path("count").asLong();
    }

    public String document(String isbn) throws IOException, InterruptedException {
        return envoyer("GET", "/" + INDEX + "/_doc/" + isbn, null);
    }

    public void reindexer(Livre livre) throws IOException, InterruptedException {
        envoyer("PUT", "/" + INDEX + "/_doc/" + livre.isbn() + "?refresh=true",
                livre.versJson(mapper));
    }

    public String rechercher(String texte, int taille) throws IOException, InterruptedException {
        return envoyer("POST", "/" + INDEX + "/_search",
                RequeteElastic.recherche(mapper, texte, taille));
    }

    public String rechercherApres(String texte, int taille, double score, String isbn)
            throws IOException, InterruptedException {
        return envoyer("POST", "/" + INDEX + "/_search",
                RequeteElastic.apres(mapper, texte, taille, new Object[]{score, isbn}));
    }

    public String agreger() throws IOException, InterruptedException {
        return envoyer("POST", "/" + INDEX + "/_search", RequeteElastic.agregation(mapper));
    }

    private String envoyer(String methode, String chemin, String corps)
            throws IOException, InterruptedException {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + chemin))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json");
        if (corps == null) {
            b.method(methode, HttpRequest.BodyPublishers.noBody());
        } else {
            b.method(methode, HttpRequest.BodyPublishers.ofString(corps, StandardCharsets.UTF_8));
        }
        HttpResponse<String> r = client.send(b.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (r.statusCode() >= 300) {
            throw new IllegalStateException(methode + " " + chemin + " -> " + r.statusCode()
                    + "\n" + r.body());
        }
        return r.body();
    }
}
