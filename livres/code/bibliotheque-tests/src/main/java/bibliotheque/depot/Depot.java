package bibliotheque.depot;

import bibliotheque.domaine.Identifiable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/** Dépôt générique en mémoire (chapitre 2) : l'ancêtre du PanacheRepository de Quarkus. */
public class Depot<T extends Identifiable<ID>, ID> {

    private final Map<ID, T> donnees = new LinkedHashMap<>();

    public T sauver(T objet) {
        donnees.put(objet.getId(), objet);
        return objet;
    }

    public Optional<T> trouver(ID id) {
        return Optional.ofNullable(donnees.get(id));
    }

    public List<T> tous() {
        return new ArrayList<>(donnees.values());
    }

    public List<T> filtrer(Predicate<T> condition) {
        return donnees.values().stream().filter(condition).toList();
    }

    public boolean supprimer(ID id) {
        return donnees.remove(id) != null;
    }

    public long compter() {
        return donnees.size();
    }
}
