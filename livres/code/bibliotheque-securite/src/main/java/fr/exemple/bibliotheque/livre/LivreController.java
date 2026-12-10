package fr.exemple.bibliotheque.livre;

import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import fr.exemple.bibliotheque.emprunt.EmpruntRepository;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Le catalogue en HTTP : /livres. Les objets renvoyés deviennent du JSON. */
@RestController
@RequestMapping("/livres")
public class LivreController {

    private final LivreRepository livres;
    private final EmpruntRepository emprunts;

    LivreController(LivreRepository livres, EmpruntRepository emprunts) {     // un seul constructeur : Spring l'utilise, sans @Autowired
        this.livres = livres;
        this.emprunts = emprunts;
    }

    @GetMapping
    public List<LivreReponse> lister(@RequestParam(required = false) String auteur,
                                 @RequestParam(required = false) String titre) {
        List<Livre> trouves;
        if (auteur != null) {
            trouves = livres.findByAuteurOrderByAnnee(auteur);           // /livres?auteur=Victor Hugo
        } else if (titre != null) {
            trouves = livres.findByTitreContainingIgnoreCase(titre);     // /livres?titre=mis
        } else {
            trouves = livres.findAll(Sort.by("titre"));
        }
        return trouves.stream().map(this::dto).toList();
    }

    @GetMapping("/{isbn}")
    public LivreReponse trouver(@PathVariable String isbn) {
        return dto(charger(isbn));
    }

    private LivreReponse dto(Livre livre) {
        return LivreReponse.depuis(
                livre, !emprunts.existsByLivreIdAndRetourIsNull(livre.getId()));
    }

    @PostMapping
    @PreAuthorize("hasRole('BIBLIOTHECAIRE')")
    @Transactional
    public ResponseEntity<LivreReponse> creer(@Valid @RequestBody LivreDto dto) {
        if (livres.existsByIsbn(dto.isbn())) {
            throw new RegleMetierException("un livre avec l'ISBN " + dto.isbn() + " existe déjà");
        }
        Livre livre = livres.save(dto.versEntite());
        return ResponseEntity.created(URI.create("/livres/" + livre.getIsbn())).body(dto(livre));
    }

    @PutMapping("/{isbn}")
    @PreAuthorize("hasRole('BIBLIOTHECAIRE')")
    @Transactional
    public LivreReponse modifier(@PathVariable String isbn, @Valid @RequestBody LivreDto dto) {
        Livre livre = charger(isbn);
        dto.copierDans(livre);          // entité « gérée » : enregistrée à la fin de la transaction
        return dto(livre);
    }

    @DeleteMapping("/{isbn}")
    @PreAuthorize("hasRole('BIBLIOTHECAIRE')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void supprimer(@PathVariable String isbn) {
        livres.delete(charger(isbn));
    }

    private Livre charger(String isbn) {
        return livres.findByIsbn(isbn)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
    }
}
