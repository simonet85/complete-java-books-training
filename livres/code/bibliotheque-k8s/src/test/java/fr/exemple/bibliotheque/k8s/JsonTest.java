package fr.exemple.bibliotheque.k8s;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class JsonTest {

    @Test
    void echappeLesGuillemetsEtLesSautsDeLigne() {
        assertEquals("\"un \\\"livre\\\"\\nposé\"", Json.chaine("un \"livre\"\nposé"));
    }

    @Test
    void construitUnObjetDansLOrdreDesCles() {
        assertEquals("{\"isbn\":\"42\",\"titre\":\"La mer\"}",
                Json.objet("isbn", Json.chaine("42"), "titre", Json.chaine("La mer")));
    }
}
