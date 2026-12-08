package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.DepotAdherents;
import fr.exemple.bibliotheque.domaine.adherent.Adherent;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DepotAdherentsEnMemoire implements DepotAdherents {

    private final Map<AdherentId, Adherent> donnees = new LinkedHashMap<>();

    @Override
    public void enregistrer(Adherent adherent) {
        donnees.put(adherent.id(), adherent);
    }

    @Override
    public Optional<Adherent> parId(AdherentId id) {
        return Optional.ofNullable(donnees.get(id));
    }

    @Override
    public List<Adherent> tous() {
        return donnees.values().stream()
                .sorted(Comparator.comparing(adherent -> adherent.id().valeur()))
                .toList();
    }
}
