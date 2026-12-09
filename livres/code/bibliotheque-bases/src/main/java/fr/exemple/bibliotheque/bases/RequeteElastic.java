package fr.exemple.bibliotheque.bases;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/** Fabrique les requetes JSON envoyees a Elasticsearch. */
public final class RequeteElastic {

    private RequeteElastic() {
    }

    public static String recherche(ObjectMapper mapper, String texte, int taille)
            throws JsonProcessingException {
        ObjectNode racine = mapper.createObjectNode();
        racine.put("size", taille);
        racine.put("track_total_hits", true);
        ArrayNode source = racine.putArray("_source");
        for (String champ : new String[]{"isbn", "titre", "auteur", "annee", "genre"}) {
            source.add(champ);
        }
        ObjectNode multi = racine.putObject("query").putObject("multi_match");
        multi.put("query", texte);
        multi.putArray("fields").add("titre^2").add("resume");
        multi.put("type", "best_fields");
        multi.put("operator", "and");
        racine.putObject("highlight").putObject("fields").putObject("titre");
        return mapper.writeValueAsString(racine);
    }

    public static String agregation(ObjectMapper mapper) throws JsonProcessingException {
        ObjectNode racine = mapper.createObjectNode();
        racine.put("size", 0);
        ObjectNode aggs = racine.putObject("aggs");
        ObjectNode parGenre = aggs.putObject("par_genre").putObject("terms");
        parGenre.put("field", "genre");
        parGenre.put("size", 10);
        aggs.putObject("annees").putObject("stats").put("field", "annee");
        return mapper.writeValueAsString(racine);
    }

    public static String apres(ObjectMapper mapper, String texte, int taille, Object[] tri)
            throws JsonProcessingException {
        ObjectNode racine = (ObjectNode) mapper.readTree(recherche(mapper, texte, taille));
        ArrayNode rechercheApres = racine.putArray("search_after");
        for (Object valeur : tri) {
            if (valeur instanceof Integer i) {
                rechercheApres.add(i);
            } else if (valeur instanceof Long l) {
                rechercheApres.add(l);
            } else if (valeur instanceof Double d) {
                rechercheApres.add(d);
            } else if (valeur instanceof Float f) {
                rechercheApres.add(f);
            } else {
                rechercheApres.add(String.valueOf(valeur));
            }
        }
        ArrayNode ordre = racine.putArray("sort");
        ordre.addObject().putObject("_score").put("order", "desc");
        ordre.addObject().putObject("isbn").put("order", "asc");
        return mapper.writeValueAsString(racine);
    }
}
