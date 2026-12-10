package fr.exemple.bibliotheque.emprunt;

import fr.exemple.bibliotheque.membre.Membre;
import fr.exemple.bibliotheque.membre.MembreRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Les alertes de l'application mobile, calculées depuis les prêts réels. */
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private static final DateTimeFormatter JOUR_MOIS =
            DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH);

    private final ServiceEmprunt emprunts;
    private final MembreRepository membres;

    NotificationController(ServiceEmprunt emprunts, MembreRepository membres) {
        this.emprunts = emprunts;
        this.membres = membres;
    }

    @GetMapping
    @PreAuthorize("hasRole('BIBLIOTHECAIRE') or #idMembre == @utilisateurCourant.idMembre()")
    public List<AlerteDto> alertes(@RequestParam Long idMembre) {
        LocalDate jour = emprunts.dateCourante();
        List<Emprunt> prets = emprunts.empruntsDuMembre(idMembre);
        List<AlerteDto> alertes = new ArrayList<>();

        for (Emprunt pret : prets) {
            if (!pret.enCours()) {
                continue;
            }
            long retard = pret.joursDeRetard(jour);
            if (retard > 0) {
                alertes.add(new AlerteDto(
                        "retard-" + pret.getId(),
                        "retard",
                        "« " + pret.getLivre().getTitre() + " » : " + retard + " jours de retard",
                        pret.getFinPrevue(),
                        pret.getLivre().getIsbn()));
            } else if (ChronoUnit.DAYS.between(jour, pret.getFinPrevue()) <= 5) {
                alertes.add(new AlerteDto(
                        "echeance-" + pret.getId(),
                        "avertissement",
                        "« " + pret.getLivre().getTitre() + " » est à rendre avant le "
                                + pret.getFinPrevue().format(JOUR_MOIS),
                        pret.getFinPrevue(),
                        pret.getLivre().getIsbn()));
            }
        }

        long enCours = prets.stream().filter(Emprunt::enCours).count();
        String nom = membres.findById(idMembre).map(Membre::getNom).orElse("Membre " + idMembre);
        alertes.add(new AlerteDto(
                "bienvenue-" + idMembre,
                "info",
                nom + " : " + enCours + (enCours > 1 ? " emprunts" : " emprunt") + " en cours",
                jour,
                null));
        return alertes;
    }
}
