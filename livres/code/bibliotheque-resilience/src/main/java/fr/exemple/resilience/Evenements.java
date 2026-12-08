package fr.exemple.resilience;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Evenements {

    public static final String EMPRUNT_CREE = "EMPRUNT_CREE";
    private static final ObjectMapper JSON = new ObjectMapper();

    private Evenements() {}

    public static String empruntCree(long empruntId, String isbn, String adherent) {
        try {
            Map<String, Object> evenement = new LinkedHashMap<>();
            evenement.put("empruntId", empruntId);
            evenement.put("isbn", isbn);
            evenement.put("adherent", adherent);
            return JSON.writeValueAsString(evenement);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
