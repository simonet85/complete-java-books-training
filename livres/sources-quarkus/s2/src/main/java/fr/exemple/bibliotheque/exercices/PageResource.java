package fr.exemple.bibliotheque.exercices;

import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.livre.LivreDto;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import java.util.List;

/** Mini-projet 6 : le catalogue page par page. */
@Path("/catalogue")
public class PageResource {

    public record PageDeLivres(int numero, int pages, long total, List<LivreDto> livres) { }

    @GET
    public PageDeLivres page(@QueryParam("numero") @DefaultValue("0") int numero,
                             @QueryParam("taille") @DefaultValue("10") int taille) {
        PanacheQuery<Livre> requete = Livre.findAll(Sort.by("titre"));
        List<Livre> livres = requete.page(Page.of(numero, taille)).list();
        return new PageDeLivres(numero, requete.pageCount(), requete.count(),
                livres.stream().map(LivreDto::depuis).toList());
    }
}
