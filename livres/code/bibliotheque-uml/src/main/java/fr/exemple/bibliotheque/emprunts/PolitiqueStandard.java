package fr.exemple.bibliotheque.emprunts;

public class PolitiqueStandard implements PolitiqueRetard {

    @Override
    public double penalite(long joursDeRetard) {
        return joursDeRetard * 0.50;
    }
}
