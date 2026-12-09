package fr.exemple.bibliotheque.api.graphql;

import java.util.Map;

import fr.exemple.bibliotheque.api.catalogue.Catalogue;
import fr.exemple.bibliotheque.api.catalogue.Livre;
import fr.exemple.bibliotheque.api.catalogue.LivreDejaPresentException;
import fr.exemple.bibliotheque.api.catalogue.LivreIntrouvableException;
import graphql.GraphQLError;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;

@Controller
public class LivreGraphqlController {

    private final Catalogue catalogue;

    public LivreGraphqlController(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @QueryMapping
    public PageLivres livres(@Argument String recherche, @Argument String genre,
            @Argument Integer page, @Argument Integer taille) {
        int numeroPage = page == null ? 0 : page;
        int parPage = taille == null ? 10 : taille;
        Catalogue.PageLivre resultat = catalogue.page(recherche == null ? "" : recherche,
                genre == null ? "" : genre, numeroPage, parPage);
        return new PageLivres(resultat.contenu().stream().map(LivreGraphql::depuis).toList(),
                resultat.page(), resultat.taille(), resultat.total(), resultat.pages());
    }

    @QueryMapping
    public LivreGraphql livre(@Argument String isbn) {
        Livre livre = catalogue.parIsbn(isbn).orElseThrow(() -> new LivreIntrouvableException(isbn));
        return LivreGraphql.depuis(livre);
    }

    @MutationMapping
    public LivreGraphql ajouterLivre(@Argument LivreInput input) {
        Livre livre = catalogue.ajouter(new Livre(input.isbn(), input.titre(), input.auteur(),
                input.annee(), input.genre(), true));
        return LivreGraphql.depuis(livre);
    }

    @GraphQlExceptionHandler
    GraphQLError livreIntrouvable(LivreIntrouvableException ex) {
        return GraphQLError.newError()
                .errorType(ErrorType.NOT_FOUND)
                .message(ex.getMessage())
                .extensions(Map.of("code", "LIVRE_INTROUVABLE"))
                .build();
    }

    @GraphQlExceptionHandler
    GraphQLError livreDejaPresent(LivreDejaPresentException ex) {
        return GraphQLError.newError()
                .errorType(ErrorType.BAD_REQUEST)
                .message(ex.getMessage())
                .extensions(Map.of("code", "LIVRE_DEJA_PRESENT"))
                .build();
    }
}
