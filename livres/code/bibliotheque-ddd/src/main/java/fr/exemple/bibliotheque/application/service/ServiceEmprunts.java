package fr.exemple.bibliotheque.application.service;

import fr.exemple.bibliotheque.application.port.entree.ConsulterEmprunts;
import fr.exemple.bibliotheque.application.port.entree.EmprunterLivre;
import fr.exemple.bibliotheque.application.port.entree.RendreLivre;
import fr.exemple.bibliotheque.application.port.sortie.BusEvenements;
import fr.exemple.bibliotheque.application.port.sortie.DepotAdherents;
import fr.exemple.bibliotheque.application.port.sortie.DepotEmprunts;
import fr.exemple.bibliotheque.application.port.sortie.DepotLivres;
import fr.exemple.bibliotheque.application.port.sortie.GenerateurId;
import fr.exemple.bibliotheque.application.port.sortie.Horloge;
import fr.exemple.bibliotheque.application.port.sortie.UniteDeTravail;
import fr.exemple.bibliotheque.application.resultat.EmpruntVue;
import fr.exemple.bibliotheque.application.resultat.LivreVue;
import fr.exemple.bibliotheque.domaine.adherent.Adherent;
import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.commun.EvenementDomaine;
import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.emprunt.Emprunt;
import fr.exemple.bibliotheque.domaine.livre.Isbn;
import fr.exemple.bibliotheque.domaine.livre.Livre;
import fr.exemple.bibliotheque.domaine.service.AttributionExemplaire;
import fr.exemple.bibliotheque.domaine.service.PolitiquePret;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class ServiceEmprunts implements EmprunterLivre, RendreLivre, ConsulterEmprunts {

    private final DepotLivres livres;
    private final DepotAdherents adherents;
    private final DepotEmprunts emprunts;
    private final GenerateurId generateurId;
    private final Horloge horloge;
    private final BusEvenements bus;
    private final UniteDeTravail uniteDeTravail;
    private final PolitiquePret politique;
    private final AttributionExemplaire attribution;

    public ServiceEmprunts(DepotLivres livres, DepotAdherents adherents, DepotEmprunts emprunts,
                           GenerateurId generateurId, Horloge horloge, BusEvenements bus,
                           UniteDeTravail uniteDeTravail, PolitiquePret politique,
                           AttributionExemplaire attribution) {
        this.livres = livres;
        this.adherents = adherents;
        this.emprunts = emprunts;
        this.generateurId = generateurId;
        this.horloge = horloge;
        this.bus = bus;
        this.uniteDeTravail = uniteDeTravail;
        this.politique = politique;
        this.attribution = attribution;
    }

    @Override
    public EmpruntVue executer(EmprunterLivre.Commande commande) {
        Resultat<EmpruntVue> resultat = uniteDeTravail.executer(() -> {
            Livre livre = livres.parIsbnVerrouille(commande.isbn())
                    .orElseThrow(() -> new RegleMetierException("LIVRE_INTROUVABLE",
                            "livre introuvable : " + commande.isbn()));
            Adherent adherent = adherents.parId(commande.adherent())
                    .orElseThrow(() -> new RegleMetierException("ADHERENT_INTROUVABLE",
                            "adhérent introuvable : " + commande.adherent()));
            if (!adherent.actif()) {
                throw new RegleMetierException("ADHERENT_INACTIF",
                        "adhérent inactif : " + adherent.id());
            }
            List<Emprunt> actifs = emprunts.actifsPour(livre.isbn());
            if (actifs.size() >= livre.exemplaires()) {
                throw new RegleMetierException("INDISPONIBLE",
                        livre.titre() + " n'a plus d'exemplaire disponible");
            }
            if (emprunts.actifsPour(adherent.id()).size() >= politique.quota(adherent.formule())) {
                throw new RegleMetierException("QUOTA_ATTEINT",
                        "quota de " + politique.quota(adherent.formule()) + " atteint pour " + adherent.id());
            }
            Set<Integer> pris = actifs.stream().map(Emprunt::numeroExemplaire).collect(Collectors.toSet());
            int numero = attribution.premierLibre(livre, pris);
            Emprunt emprunt = Emprunt.ouvrir(generateurId.prochainEmprunt(), livre.isbn(),
                    adherent.id(), numero, politique.periodeDe(horloge.aujourdhui()));
            emprunts.enregistrer(emprunt);
            return new Resultat<>(EmpruntVue.de(emprunt), emprunt.evenements());
        });
        bus.publier(resultat.evenements());
        return resultat.valeur();
    }

    @Override
    public EmpruntVue executer(RendreLivre.Commande commande) {
        Resultat<EmpruntVue> resultat = uniteDeTravail.executer(() -> {
            Emprunt emprunt = emprunts.parId(commande.emprunt())
                    .orElseThrow(() -> new RegleMetierException("EMPRUNT_INTROUVABLE",
                            "emprunt introuvable : " + commande.emprunt()));
            Emprunt rendu = emprunt.rendre(horloge.aujourdhui());
            emprunts.enregistrer(rendu);
            return new Resultat<>(EmpruntVue.de(rendu), rendu.evenements());
        });
        bus.publier(resultat.evenements());
        return resultat.valeur();
    }

    @Override
    public List<EmpruntVue> enCours(AdherentId adherent) {
        verifierAdherent(adherent);
        return emprunts.actifsPour(adherent).stream()
                .sorted(Comparator.comparing(Emprunt::id))
                .map(EmpruntVue::de).toList();
    }

    @Override
    public List<EmpruntVue> historique(AdherentId adherent) {
        verifierAdherent(adherent);
        return emprunts.historiquePour(adherent).stream()
                .sorted(Comparator.comparing(Emprunt::id))
                .map(EmpruntVue::de).toList();
    }

    @Override
    public double penalites(AdherentId id, LocalDate aujourdhui) {
        Adherent adherent = adherents.parId(id)
                .orElseThrow(() -> new RegleMetierException("ADHERENT_INTROUVABLE",
                        "adhérent introuvable : " + id));
        double total = emprunts.historiquePour(id).stream()
                .mapToDouble(e -> politique.penalite(adherent.formule(), e.joursDeRetard(aujourdhui)))
                .sum();
        return Math.round(total * 100.0) / 100.0;
    }

    @Override
    public int disponibles(Isbn isbn) {
        Livre livre = livres.parIsbn(isbn)
                .orElseThrow(() -> new RegleMetierException("LIVRE_INTROUVABLE",
                        "livre introuvable : " + isbn));
        return Math.max(0, livre.exemplaires() - (int) emprunts.compterActifs(isbn));
    }

    @Override
    public List<LivreVue> catalogue() {
        return livres.tous().stream()
                .map(livre -> LivreVue.de(livre,
                        Math.max(0, livre.exemplaires() - (int) emprunts.compterActifs(livre.isbn()))))
                .toList();
    }

    private void verifierAdherent(AdherentId id) {
        if (adherents.parId(id).isEmpty()) {
            throw new RegleMetierException("ADHERENT_INTROUVABLE",
                    "adhérent introuvable : " + id);
        }
    }

    private record Resultat<T>(T valeur, List<EvenementDomaine> evenements) {
    }
}
