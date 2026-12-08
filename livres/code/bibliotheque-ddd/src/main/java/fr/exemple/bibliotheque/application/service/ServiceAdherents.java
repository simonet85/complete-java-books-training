package fr.exemple.bibliotheque.application.service;

import fr.exemple.bibliotheque.application.port.entree.InscrireAdherent;
import fr.exemple.bibliotheque.application.port.sortie.DepotAdherents;
import fr.exemple.bibliotheque.application.port.sortie.UniteDeTravail;
import fr.exemple.bibliotheque.domaine.adherent.Adherent;
import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;

public final class ServiceAdherents implements InscrireAdherent {

    private final DepotAdherents adherents;
    private final UniteDeTravail uniteDeTravail;

    public ServiceAdherents(DepotAdherents adherents, UniteDeTravail uniteDeTravail) {
        this.adherents = adherents;
        this.uniteDeTravail = uniteDeTravail;
    }

    @Override
    public Vue executer(Commande commande) {
        return uniteDeTravail.executer(() -> {
            if (adherents.parId(commande.id()).isPresent()) {
                throw new RegleMetierException("ADHERENT_EXISTANT",
                        "adhérent déjà inscrit : " + commande.id());
            }
            Adherent adherent = Adherent.inscrire(commande.id(), commande.nom(),
                    commande.email(), commande.formule());
            adherents.enregistrer(adherent);
            return new Vue(adherent.id(), adherent.nom(), adherent.email(),
                    adherent.formule(), adherent.actif());
        });
    }
}
