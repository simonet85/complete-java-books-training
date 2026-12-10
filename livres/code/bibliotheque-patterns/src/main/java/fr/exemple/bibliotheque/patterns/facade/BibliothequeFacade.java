package fr.exemple.bibliotheque.patterns.facade;

import fr.exemple.bibliotheque.patterns.adaptateur.SourceLivres;
import fr.exemple.bibliotheque.patterns.commandes.CommandeEmprunter;
import fr.exemple.bibliotheque.patterns.commandes.CommandeRendre;
import fr.exemple.bibliotheque.patterns.commandes.JournalCommandes;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Emprunts;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import fr.exemple.bibliotheque.patterns.evenements.BusEmprunts;
import fr.exemple.bibliotheque.patterns.evenements.ServiceEmprunts;
import fr.exemple.bibliotheque.patterns.validation.ChaineEmprunt;
import fr.exemple.bibliotheque.patterns.validation.DemandeEmprunt;
import fr.exemple.bibliotheque.patterns.validation.Validateur;
import java.time.LocalDate;
import java.util.List;

/**
 * La façade : un point d'entrée simple qui assemble catalogue, validation,
 * commandes et événements. L'appelant ne voit aucune de ces pièces.
 */
public final class BibliothequeFacade {

    private final SourceLivres catalogue;
    private final Emprunts emprunts;
    private final ServiceEmprunts service;
    private final JournalCommandes journal = new JournalCommandes();
    private final Validateur chaine = ChaineEmprunt.standard();

    public BibliothequeFacade(SourceLivres catalogue, Emprunts emprunts, BusEmprunts bus) {
        this.catalogue = catalogue;
        this.emprunts = emprunts;
        this.service = new ServiceEmprunts(catalogue, emprunts, bus);
    }

    public Emprunt emprunter(String isbn, Membre membre, LocalDate date) {
        Livre livre = catalogue.parIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("livre absent : " + isbn));
        chaine.valider(new DemandeEmprunt(livre, membre, date), emprunts.actifs());
        CommandeEmprunter commande = new CommandeEmprunter(service, livre, membre, date);
        journal.executer(commande);
        return service.exiger(commande.id());
    }

    public Emprunt rendre(String idEmprunt, LocalDate date) {
        journal.executer(new CommandeRendre(service, idEmprunt, date));
        return service.exiger(idEmprunt);
    }

    public void annulerDerniere() {
        journal.annulerDerniere();
    }

    public Emprunt emprunt(String id) {
        return emprunts.exiger(id);
    }

    public List<Emprunt> emprunts() {
        return emprunts.tous();
    }

    public JournalCommandes journal() {
        return journal;
    }
}
