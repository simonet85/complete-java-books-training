package bibliotheque.service;

/** Interface fonctionnelle (chapitres 1 et 4) : une lambda suffit pour en créer une. */
@FunctionalInterface
public interface PolitiqueRetard {

    double penalite(long joursDeRetard);

    PolitiqueRetard STANDARD = jours -> jours * 0.50;
    PolitiqueRetard ETUDIANT = jours -> Math.min(jours * 0.20, 5.0);
}
