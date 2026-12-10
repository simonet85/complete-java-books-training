package fr.exemple.bibliotheque.patterns.evenements;

import java.util.ArrayList;
import java.util.List;

/** Un abonné qui ne fait qu'écrire une ligne par événement. */
public final class JournalEvenements implements EcouteurEmprunt {

    private final List<String> lignes = new ArrayList<>();

    @Override
    public void recevoir(EvenementEmprunt evenement) {
        if (evenement instanceof EmpruntOuvert e) {
            lignes.add("ouverture " + e.idEmprunt() + " : " + e.isbn()
                    + " pour " + e.idMembre());
        } else if (evenement instanceof LivreRendu e) {
            lignes.add("retour " + e.idEmprunt() + " : pénalité " + e.penalite() + " €");
        } else if (evenement instanceof RetardConstate e) {
            lignes.add("retard " + e.idEmprunt() + " : " + e.joursRetard() + " jour(s)");
        }
    }

    public List<String> lignes() {
        return List.copyOf(lignes);
    }
}
