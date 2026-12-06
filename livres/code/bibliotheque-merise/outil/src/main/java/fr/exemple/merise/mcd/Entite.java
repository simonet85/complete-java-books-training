package fr.exemple.merise.mcd;

import java.util.List;

/** Une entité : un nom et ses propriétés, dont l'identifiant (marqué *). */
public record Entite(String nom, List<Propriete> proprietes) {

    public List<Propriete> identifiant() {
        return proprietes.stream().filter(Propriete::identifiant).toList();
    }
}
