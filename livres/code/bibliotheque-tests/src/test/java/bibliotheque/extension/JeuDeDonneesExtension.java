package bibliotheque.extension;

import bibliotheque.domaine.Livre;
import bibliotheque.domaine.Membre;
import bibliotheque.service.PolitiqueRetard;
import bibliotheque.service.ServiceEmprunt;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/** Injecte un ServiceEmprunt déjà préparé dans les tests qui le demandent. */
public class JeuDeDonneesExtension implements ParameterResolver {

    @Override
    public boolean supportsParameter(ParameterContext parametre, ExtensionContext contexte) {
        return parametre.getParameter().getType() == ServiceEmprunt.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parametre, ExtensionContext contexte) {
        if (!supportsParameter(parametre, contexte)) {
            throw new ParameterResolutionException("type non pris en charge");
        }
        ServiceEmprunt service = new ServiceEmprunt(PolitiqueRetard.STANDARD);
        service.ajouterLivre(new Livre("111", "Germinal", "Zola", "roman", 1885));
        service.ajouterLivre(new Livre("222", "Candide", "Voltaire", "conte", 1759));
        service.ajouterLivre(new Livre("333", "Nana", "Zola", "roman", 1880));
        service.inscrire(new Membre(1L, "Awa", "awa@exemple.fr"));
        service.inscrire(new Membre(2L, "Koffi", null));
        return service;
    }
}
