package fr.exemple.bibliotheque.domaine.adherent;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;

public final class Adherent {

    private final AdherentId id;
    private final String nom;
    private final String email;
    private final Formule formule;
    private final boolean actif;

    public Adherent(AdherentId id, String nom, String email, Formule formule, boolean actif) {
        if (nom == null || nom.isBlank()) {
            throw new RegleMetierException("NOM_INVALIDE", "nom obligatoire");
        }
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new RegleMetierException("EMAIL_INVALIDE", "adresse électronique invalide : " + email);
        }
        this.id = id;
        this.nom = nom.strip();
        this.email = email.strip();
        this.formule = formule;
        this.actif = actif;
    }

    public static Adherent inscrire(AdherentId id, String nom, String email, Formule formule) {
        return new Adherent(id, nom, email, formule, true);
    }

    public Adherent desactiver() {
        return new Adherent(id, nom, email, formule, false);
    }

    public AdherentId id() {
        return id;
    }

    public String nom() {
        return nom;
    }

    public String email() {
        return email;
    }

    public Formule formule() {
        return formule;
    }

    public boolean actif() {
        return actif;
    }
}
