package fr.exemple.bibliotheque.demo;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.exemple.bibliotheque.audit.JournalAuditRepository;
import fr.exemple.bibliotheque.batch.AmendeRepository;
import fr.exemple.bibliotheque.emprunt.EmpruntRepository;
import fr.exemple.bibliotheque.livre.LivreRepository;

@RestController
@RequestMapping("/etat")
public class EtatControleur {

    private final LivreRepository livres;
    private final EmpruntRepository emprunts;
    private final AmendeRepository amendes;
    private final JournalAuditRepository journal;

    public EtatControleur(LivreRepository livres, EmpruntRepository emprunts, AmendeRepository amendes,
            JournalAuditRepository journal) {
        this.livres = livres;
        this.emprunts = emprunts;
        this.amendes = amendes;
        this.journal = journal;
    }

    @GetMapping
    public Etat etat() {
        return new Etat(livres.count(), emprunts.countByRetourIsNull(), amendes.count(), journal.count());
    }

    public record Etat(long livres, long empruntsEnCours, long amendes, long lignesAudit) {
    }
}
