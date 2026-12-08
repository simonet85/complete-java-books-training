package fr.exemple.bibliotheque.application.port.sortie;

import fr.exemple.bibliotheque.domaine.adherent.Adherent;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;

import java.util.List;
import java.util.Optional;

public interface DepotAdherents {

    void enregistrer(Adherent adherent);

    Optional<Adherent> parId(AdherentId id);

    List<Adherent> tous();
}
