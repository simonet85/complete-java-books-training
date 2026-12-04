package fr.exemple.bibliotheque.exercices;

import fr.exemple.bibliotheque.emprunt.EmpruntDto;
import fr.exemple.bibliotheque.emprunt.EmpruntRepository;
import fr.exemple.bibliotheque.emprunt.PolitiqueRetard;
import fr.exemple.bibliotheque.emprunt.ServiceEmprunt;
import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.livre.LivreDto;
import fr.exemple.bibliotheque.membre.MembreDto;
import fr.exemple.bibliotheque.membre.MembreRepository;
import io.smallrye.common.annotation.Identifier;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Map;

/** Points d'accès servant seulement à vérifier les corrigés. */
@Path("/exercices")
public class ExercicesResource {

    @Inject
    @Identifier("etudiant")
    PolitiqueRetard politiqueEtudiant;

    @Inject
    PolitiqueRetard politiqueParDefaut;

    @Inject
    MembreRepository membres;

    @Inject
    EmpruntRepository emprunts;

    @Inject
    ServiceEmprunt service;

    @Inject
    DemarrageCatalogue demarrage;

    @GET
    @Path("/penalites/{jours}")
    public Map<String, Double> penalites(@PathParam("jours") long jours) {
        return Map.of("standard", politiqueParDefaut.penalite(jours), "etudiant", politiqueEtudiant.penalite(jours));
    }

    @GET
    @Path("/demarrage")
    public long demarrage() {
        return demarrage.livresAuDemarrage();
    }

    @GET
    @Path("/genre/{genre}")
    public List<LivreDto> parGenre(@PathParam("genre") String genre) {
        return Livre.parGenre(genre).stream().map(LivreDto::depuis).toList();
    }

    @GET
    @Path("/auteur/{auteur}/nombre")
    public long nombreParAuteur(@PathParam("auteur") String auteur) {
        return Livre.count("auteur", auteur);
    }

    @GET
    @Path("/membres")
    public List<MembreDto> rechercher(@QueryParam("debut") String debut) {
        return membres.rechercher(debut).stream().map(MembreDto::depuis).toList();
    }

    @POST
    @Path("/prolonger/{id}")
    public EmpruntDto prolonger(@PathParam("id") Long id) {
        return EmpruntDto.depuis(service.prolonger(id));
    }

    @GET
    @Path("/populaires")
    public List<String> populaires() {
        return emprunts.titresLesPlusEmpruntes(3);
    }

    @GET
    @Path("/historique/{idMembre}")
    public List<EmpruntDto> historique(@PathParam("idMembre") Long idMembre) {
        return emprunts.duMembre(idMembre).stream().map(EmpruntDto::depuis).toList();
    }

    @GET
    @Path("/chronometre")
    public long appels() {
        return ChronometreInterceptor.APPELS.get();
    }
}
