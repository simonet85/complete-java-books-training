package bibliotheque.validation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import bibliotheque.domaine.Livre;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.IntRange;

class ValidateurProprietesTest {

    @Property
    void unTitreAlphabetiqueCourtEstAccepte(@ForAll("titresValides") String titre) {
        Livre livre = new Livre("111", titre, "Zola", "roman", 1885);
        assertTrue(Validateur.valider(livre).isEmpty());
    }

    @Property
    void unTitreTropLongEstToujoursRefuse(
            @ForAll @IntRange(min = 201, max = 400) int longueur) {
        Livre livre = new Livre("111", "x".repeat(longueur), "Zola", "roman", 1885);
        assertTrue(Validateur.valider(livre).contains("titre dépasse 200 caractères"));
    }

    @Property
    void unTitreBlancEstToujoursRefuse(@ForAll("blancs") String titre) {
        List<String> erreurs = Validateur.valider(new Livre("111", titre, "Zola", "roman", 1885));
        assertTrue(erreurs.contains("titre est obligatoire"), erreurs.toString());
    }

    @Provide
    Arbitrary<String> titresValides() {
        return Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(200);
    }

    @Provide
    Arbitrary<String> blancs() {
        return Arbitraries.of("", " ", "\t", "\n", "  \t ");
    }
}
