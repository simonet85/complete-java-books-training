package fr.exemple.bibliotheque.application.port.sortie;

import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.emprunt.Emprunt;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

import java.util.List;
import java.util.Optional;

public interface DepotEmprunts {

    void enregistrer(Emprunt emprunt);

    Optional<Emprunt> parId(EmpruntId id);

    List<Emprunt> actifsPour(Isbn isbn);

    List<Emprunt> actifsPour(AdherentId adherent);

    List<Emprunt> historiquePour(AdherentId adherent);

    long compterActifs(Isbn isbn);

    List<Emprunt> tous();
}
