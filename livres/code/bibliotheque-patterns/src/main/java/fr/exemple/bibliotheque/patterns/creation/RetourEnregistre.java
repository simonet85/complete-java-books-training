package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;

public final class RetourEnregistre implements Notification {

    private final Emprunt emprunt;

    public RetourEnregistre(Emprunt emprunt) {
        this.emprunt = emprunt;
    }

    @Override
    public String sujet() {
        return "Retour enregistré";
    }

    @Override
    public String message() {
        String texte = "L'emprunt " + emprunt.id() + " (" + emprunt.livre().titre()
                + ") est rendu le " + emprunt.dateRetourEffective() + ".";
        if (emprunt.penalite().signum() > 0) {
            texte += " Pénalité : " + emprunt.penalite() + " €.";
        }
        return texte;
    }
}
