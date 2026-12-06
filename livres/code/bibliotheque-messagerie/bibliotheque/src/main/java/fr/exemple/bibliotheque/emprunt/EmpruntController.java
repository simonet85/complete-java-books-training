package fr.exemple.bibliotheque.emprunt;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/emprunts")
public class EmpruntController {

    private final ServiceEmprunt service;

    EmpruntController(ServiceEmprunt service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpruntDto emprunter(@Valid @RequestBody DemandeEmprunt demande) {
        return EmpruntDto.depuis(service.emprunter(demande.isbn(), demande.idMembre()));
    }

    @PostMapping("/{id}/retour")
    public EmpruntDto rendre(@PathVariable Long id) {
        return EmpruntDto.depuis(service.rendre(id));
    }

    @GetMapping("/en-retard")
    public List<EmpruntDto> enRetard() {
        return service.enRetard().stream().map(EmpruntDto::depuis).toList();
    }

    /** Envoie les rappels de retard tout de suite (sans attendre l'heure prévue, chapitre 7). */
    @PostMapping("/rappels")
    public Rappels rappels() {
        return new Rappels(service.publierRappels());
    }

    public record Rappels(int envoyes) { }

    @GetMapping("/penalites/{idMembre}")
    public Penalites penalites(@PathVariable Long idMembre) {
        return new Penalites(idMembre, service.penalites(idMembre));
    }

    public record Penalites(Long idMembre, BigDecimal montant) { }
}
