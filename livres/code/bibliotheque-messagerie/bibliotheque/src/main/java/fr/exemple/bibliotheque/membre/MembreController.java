package fr.exemple.bibliotheque.membre;

import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/membres")
public class MembreController {

    private final MembreRepository membres;

    MembreController(MembreRepository membres) {
        this.membres = membres;
    }

    @GetMapping
    public List<MembreDto> lister() {
        return membres.findAll().stream().map(MembreDto::depuis).toList();
    }

    @GetMapping("/{id}")
    public MembreDto trouver(@PathVariable Long id) {
        return membres.findById(id)
                .map(MembreDto::depuis)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun membre n° " + id));
    }

    @PostMapping
    public ResponseEntity<MembreDto> inscrire(@Valid @RequestBody MembreDto dto) {
        if (membres.existsByEmail(dto.email())) {
            throw new RegleMetierException("email déjà utilisé : " + dto.email());
        }
        Membre membre = membres.save(new Membre(dto.nom(), dto.email()));   // save : sa propre transaction
        return ResponseEntity.created(URI.create("/membres/" + membre.getId())).body(MembreDto.depuis(membre));
    }
}
