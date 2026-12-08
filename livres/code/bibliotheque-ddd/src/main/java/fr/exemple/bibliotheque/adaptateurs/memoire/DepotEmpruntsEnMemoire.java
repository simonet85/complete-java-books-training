package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.DepotEmprunts;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.emprunt.Emprunt;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DepotEmpruntsEnMemoire implements DepotEmprunts {

    private final Map<EmpruntId, Emprunt> donnees = new LinkedHashMap<>();

    @Override
    public void enregistrer(Emprunt emprunt) {
        donnees.put(emprunt.id(), emprunt);
    }

    @Override
    public Optional<Emprunt> parId(EmpruntId id) {
        return Optional.ofNullable(donnees.get(id));
    }

    @Override
    public List<Emprunt> actifsPour(Isbn isbn) {
        return donnees.values().stream()
                .filter(e -> e.enCours() && e.isbn().equals(isbn))
                .toList();
    }

    @Override
    public List<Emprunt> actifsPour(AdherentId adherent) {
        return donnees.values().stream()
                .filter(e -> e.enCours() && e.adherent().equals(adherent))
                .toList();
    }

    @Override
    public List<Emprunt> historiquePour(AdherentId adherent) {
        return donnees.values().stream()
                .filter(e -> e.adherent().equals(adherent))
                .toList();
    }

    @Override
    public long compterActifs(Isbn isbn) {
        return actifsPour(isbn).size();
    }

    @Override
    public List<Emprunt> tous() {
        return donnees.values().stream()
                .sorted(Comparator.comparing(Emprunt::id))
                .toList();
    }
}
