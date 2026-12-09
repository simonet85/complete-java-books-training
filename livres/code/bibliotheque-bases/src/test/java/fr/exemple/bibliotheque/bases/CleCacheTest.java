package fr.exemple.bibliotheque.bases;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CleCacheTest {

    @Test
    void la_cle_ajoute_le_prefixe_et_retire_les_espaces() {
        assertEquals("livre:json:9780000000042", CleCache.cle(" 9780000000042 "));
    }

    @Test
    void un_isbn_trop_court_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> CleCache.cle("978"));
    }

    @Test
    void un_isbn_non_numerique_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> CleCache.cle("97800000000AB"));
    }

    @Test
    void une_cle_null_est_refusee() {
        assertThrows(IllegalArgumentException.class, () -> CleCache.cle(null));
    }
}
