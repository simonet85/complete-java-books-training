package fr.exemple.bibliotheque.bases;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Un livre du catalogue : la meme fiche dans les quatre moteurs. */
public record Livre(String isbn, String titre, String auteur, String genre, int annee,
                    boolean disponible, String resume, int emprunts, LocalDateTime creeLe) {

    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public Map<String, Object> versMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("isbn", isbn);
        m.put("titre", titre);
        m.put("auteur", auteur);
        m.put("genre", genre);
        m.put("annee", annee);
        m.put("disponible", disponible);
        m.put("resume", resume);
        m.put("emprunts", emprunts);
        m.put("creeLe", FORMAT.format(creeLe));
        return m;
    }

    public String versJson(ObjectMapper mapper) throws JsonProcessingException {
        return mapper.writeValueAsString(versMap());
    }

    public static Livre depuis(ResultSet rs) throws SQLException {
        return new Livre(
                rs.getString("isbn").trim(),
                rs.getString("titre"),
                rs.getString("auteur"),
                rs.getString("genre"),
                rs.getInt("annee"),
                rs.getBoolean("disponible"),
                rs.getString("resume"),
                rs.getInt("emprunts"),
                rs.getTimestamp("cree_le").toLocalDateTime());
    }
}
