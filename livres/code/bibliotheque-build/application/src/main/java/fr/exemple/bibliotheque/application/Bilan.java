package fr.exemple.bibliotheque.application;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class Bilan {

    private final List<Emprunt> emprunts;

    public Bilan(List<Emprunt> emprunts) {
        this.emprunts = List.copyOf(emprunts);
    }

    public static Bilan de(ServiceEmprunt service) {
        return new Bilan(service.emprunts());
    }

    public int nombreEmprunts() {
        return emprunts.size();
    }

    public long nombreEnRetard() {
        return emprunts.stream().filter(Emprunt::enRetard).count();
    }

    public BigDecimal totalPenalites() {
        return emprunts.stream()
                .map(Emprunt::penalite)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Optional<Emprunt> plusRetardataire() {
        return emprunts.stream()
                .filter(Emprunt::enRetard)
                .max(Comparator.comparingInt(Emprunt::joursRetard));
    }

    public String resume() {
        return String.format(Locale.ROOT, "%d emprunts, %d en retard, %s EUR de penalites",
                nombreEmprunts(), nombreEnRetard(), totalPenalites().toPlainString());
    }
}
