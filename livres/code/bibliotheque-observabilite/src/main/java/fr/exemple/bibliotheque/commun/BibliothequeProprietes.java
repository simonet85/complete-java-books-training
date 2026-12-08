package fr.exemple.bibliotheque.commun;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Les réglages de la bibliothèque, lus dans application.properties (préfixe « bibliotheque. »),
 * dans les variables d'environnement ou sur la ligne de commande, et vérifiés au démarrage.
 *
 * @param dureeJours       durée d'un emprunt          bibliotheque.duree-jours
 * @param maxEmprunts      emprunts en cours par membre bibliotheque.max-emprunts
 * @param penaliteParJour  euros par jour de retard     bibliotheque.penalite-par-jour
 * @param politique        calcul des pénalités : standard ou clemente bibliotheque.politique
 * @param aujourdhui       date fixe, pour les démonstrations (vide : la vraie date)
 * @param delaiEmpruntMs   attente artificielle avant d'enregistrer un emprunt (0 : aucune) ;
 *                         sert à fabriquer un incident de lenteur dans le tome 18
 */
@Validated
@ConfigurationProperties(prefix = "bibliotheque")
public record BibliothequeProprietes(
        @DefaultValue("21") @Positive int dureeJours,
        @DefaultValue("3") @Min(1) int maxEmprunts,
        @DefaultValue("0.50") BigDecimal penaliteParJour,
        @DefaultValue("standard") String politique,
        LocalDate aujourdhui,
        @DefaultValue("0") @Min(0) long delaiEmpruntMs) {
}
