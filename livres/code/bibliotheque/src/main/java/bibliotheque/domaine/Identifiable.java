package bibliotheque.domaine;

/** Tout objet rangé dans un Depot doit fournir son identifiant (chapitre 2). */
public interface Identifiable<ID> {
    ID getId();
}
