package fr.exemple.assistant.outils;

import fr.exemple.assistant.catalogue.Catalogue;
import fr.exemple.assistant.catalogue.Livre;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Chapitre 4 : des méthodes Java que Claude peut demander d'appeler. La description dit à Claude
 * à quoi sert chaque outil ; c'est notre code qui l'exécute, jamais le modèle.
 */
@Component
public class OutilsCatalogue {

    private static final Logger LOG = LoggerFactory.getLogger(OutilsCatalogue.class);

    private final Catalogue catalogue;

    OutilsCatalogue(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @Tool(description = "Cherche dans le catalogue les livres d'un auteur (nom complet ou partie du nom)")
    public List<Livre> chercherParAuteur(@ToolParam(description = "le nom de l'auteur, par exemple Hugo") String auteur) {
        List<Livre> trouves = catalogue.parAuteur(auteur);
        LOG.info("outil chercherParAuteur(\"{}\") : {} livre(s)", auteur, trouves.size());
        return trouves;
    }

    @Tool(description = "Liste les livres d'un genre du catalogue : roman, conte, aventure ou récit")
    public List<Livre> chercherParGenre(@ToolParam(description = "le genre") String genre) {
        List<Livre> trouves = catalogue.parGenre(genre);
        LOG.info("outil chercherParGenre(\"{}\") : {} livre(s)", genre, trouves.size());
        return trouves;
    }

    @Tool(description = "Dit si un livre est disponible à l'emprunt aujourd'hui, à partir de son ISBN")
    public String disponibilite(@ToolParam(description = "l'ISBN du livre, 13 chiffres") String isbn) {
        String reponse = catalogue.parIsbn(isbn)
                .map(l -> l.titre() + (l.disponible() ? " est disponible" : " est déjà emprunté"))
                .orElse("aucun livre avec l'ISBN " + isbn);
        LOG.info("outil disponibilite(\"{}\") : {}", isbn, reponse);
        return reponse;
    }
}
