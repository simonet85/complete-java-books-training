package bibliotheque.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bibliotheque.domaine.Livre;
import bibliotheque.domaine.Membre;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidateurTest {

    @Test
    void unLivreValideNARienAReclamer() {
        Livre livre = new Livre("111", "Germinal", "Zola", "roman", 1885);
        assertTrue(Validateur.valider(livre).isEmpty());
    }

    @Test
    void lesChampsObligatoiresSontSignalesEnsemble() {
        Livre livre = new Livre("111", " ", null, "roman", 2000);
        assertEquals(List.of("titre est obligatoire", "auteur est obligatoire"),
                Validateur.valider(livre));
    }

    @Test
    void unTitreTropLongEstRefuse() {
        Livre livre = new Livre("111", "x".repeat(201), "Zola", "roman", 1885);
        assertEquals(List.of("titre dépasse 200 caractères"), Validateur.valider(livre));
    }

    @Test
    void unEmailTropLongEstRefuse() {
        Membre membre = new Membre(1L, "Awa", "a".repeat(51) + "@exemple.fr");
        assertEquals(List.of("email dépasse 50 caractères"), Validateur.valider(membre));
    }
}
