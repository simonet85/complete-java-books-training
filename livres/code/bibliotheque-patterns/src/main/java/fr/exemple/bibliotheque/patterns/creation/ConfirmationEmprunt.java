package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;

public final class ConfirmationEmprunt implements Notification {

    private final Emprunt emprunt;

    public ConfirmationEmprunt(Emprunt emprunt) {
        this.emprunt = emprunt;
    }

    @Override
    public String sujet() {
        return "Emprunt enregistré";
    }

    @Override
    public String message() {
        return "Emprunt " + emprunt.id() + " : " + emprunt.livre().titre()
                + " pour " + emprunt.membre().nom()
                + ", retour prévu le " + emprunt.dateRetourPrevue() + ".";
    }
}
