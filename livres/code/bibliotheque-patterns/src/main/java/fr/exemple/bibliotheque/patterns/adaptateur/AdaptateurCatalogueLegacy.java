package fr.exemple.bibliotheque.patterns.adaptateur;

import fr.exemple.bibliotheque.patterns.domaine.Livre;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Traduit l'ancien catalogue vers l'interface SourceLivres du nouveau code. */
public final class AdaptateurCatalogueLegacy implements SourceLivres {

    private final ServiceCatalogueLegacy legacy;

    public AdaptateurCatalogueLegacy(ServiceCatalogueLegacy legacy) {
        this.legacy = legacy;
    }

    @Override
    public Optional<Livre> parIsbn(String isbn) {
        try {
            return Optional.of(convertir(legacy.chercher(isbn)));
        } catch (CatalogueLegacyException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Livre> tous() {
        List<Livre> resultat = new ArrayList<>();
        for (String ligne : legacy.lignes()) {
            try {
                resultat.add(convertir(ligne));
            } catch (IllegalArgumentException e) {
                // Une ligne corrompue ne doit pas empêcher de lire les autres.
            }
        }
        return List.copyOf(resultat);
    }

    private Livre convertir(String ligne) {
        String[] champs = ligne.split("\\|", -1);
        if (champs.length != 3) {
            throw new IllegalArgumentException("format legacy inattendu : " + ligne);
        }
        return new Livre(champs[0], champs[1], champs[2]);
    }
}
