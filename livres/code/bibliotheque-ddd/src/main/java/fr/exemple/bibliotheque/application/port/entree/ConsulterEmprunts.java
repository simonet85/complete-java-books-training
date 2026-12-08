package fr.exemple.bibliotheque.application.port.entree;

import fr.exemple.bibliotheque.application.resultat.EmpruntVue;
import fr.exemple.bibliotheque.application.resultat.LivreVue;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

import java.time.LocalDate;
import java.util.List;

public interface ConsulterEmprunts {

    List<EmpruntVue> enCours(AdherentId adherent);

    List<EmpruntVue> historique(AdherentId adherent);

    double penalites(AdherentId adherent, LocalDate aujourdhui);

    int disponibles(Isbn isbn);

    List<LivreVue> catalogue();
}
