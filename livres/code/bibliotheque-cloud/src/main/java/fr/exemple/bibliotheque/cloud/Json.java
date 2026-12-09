package fr.exemple.bibliotheque.cloud;

import com.fasterxml.jackson.databind.ObjectMapper;

public final class Json {

    public static final ObjectMapper MAPPER = new ObjectMapper();

    public static String ecrire(Object valeur) {
        try {
            return MAPPER.writeValueAsString(valeur);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String joli(Object valeur) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(valeur);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private Json() {
    }
}
