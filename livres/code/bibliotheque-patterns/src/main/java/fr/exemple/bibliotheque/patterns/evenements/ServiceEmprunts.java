package fr.exemple.bibliotheque.patterns.evenements;

import fr.exemple.bibliotheque.patterns.adaptateur.SourceLivres;
import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Les opérations sur les emprunts ; elles publient des événements après coup. */
public final class ServiceEmprunts {

    private final SourceLivres catalogue;
    private final Emprunts emprunts;
    private final BusEmprunts bus;

    public ServiceEmprunts(SourceLivres catalogue, Emprunts emprunts, BusEmprunts bus) {
        this.catalogue = catalogue;
        this.emprunts = emprunts;
        this.bus = bus;
    }

    public Emprunt emprunter(String isbn, Membre membre, LocalDate date) {
        Livre livre = catalogue.parIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("livre absent : " + isbn));
        Emprunt emprunt = EmpruntBuilder.pour(livre, membre).le(date).construire();
        emprunts.ajouter(emprunt);
        bus.publier(new EmpruntOuvert(emprunt.id(), isbn, membre.id(), date));
        return emprunt;
    }

    public Emprunt rendre(String id, LocalDate date) {
        Emprunt emprunt = emprunts.exiger(id);
        emprunt.constater(date);
        emprunt.rendre(date);
        bus.publier(new LivreRendu(emprunt.id(), emprunt.livre().isbn(),
                emprunt.membre().id(), date, emprunt.penalite()));
        return emprunt;
    }

    public List<Emprunt> constaterRetards(LocalDate date) {
        List<Emprunt> retards = new ArrayList<>();
        for (Emprunt emprunt : emprunts.actifs()) {
            emprunt.constater(date);
            if (emprunt.estEnRetard(date)) {
                retards.add(emprunt);
                bus.publier(new RetardConstate(emprunt.id(), emprunt.livre().isbn(),
                        emprunt.membre().id(), emprunt.joursRetard(date), date));
            }
        }
        return List.copyOf(retards);
    }

    public Emprunt exiger(String id) {
        return emprunts.exiger(id);
    }

    public void retirer(String id) {
        emprunts.retirer(id);
    }

    public void restaurer(String id, Emprunt.Instantane instantane) {
        emprunts.exiger(id).restaurer(instantane);
    }

    public List<Emprunt> tous() {
        return emprunts.tous();
    }
}
