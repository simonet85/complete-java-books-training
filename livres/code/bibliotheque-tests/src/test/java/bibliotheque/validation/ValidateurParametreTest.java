package bibliotheque.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bibliotheque.domaine.Livre;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidateurParametreTest {

    @ParameterizedTest(name = "titre {0} caractères -> {1} erreur(s)")
    @CsvSource({"200, 0", "201, 1", "250, 1"})
    void laLongueurDuTitreEstBornee(int longueur, int erreurs) {
        Livre livre = new Livre("111", "x".repeat(longueur), "Zola", "roman", 1885);
        assertEquals(erreurs, Validateur.valider(livre).size());
    }

    @ParameterizedTest(name = "titre [{0}] refusé")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void unTitreBlancEstRefuse(String titre) {
        List<String> erreurs = Validateur.valider(new Livre("111", titre, "Zola", "roman", 1885));
        assertTrue(erreurs.contains("titre est obligatoire"), erreurs.toString());
    }
}
