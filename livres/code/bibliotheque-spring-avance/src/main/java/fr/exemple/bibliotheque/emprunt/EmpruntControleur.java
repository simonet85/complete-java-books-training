package fr.exemple.bibliotheque.emprunt;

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
public class EmpruntControleur {

    private final ServiceEmprunt service;

    public EmpruntControleur(ServiceEmprunt service) {
        this.service = service;
    }

    @GetMapping
    public List<EmpruntVue> tous() {
        return service.tous();
    }

    @GetMapping("/{id}")
    public EmpruntVue parId(@PathVariable long id) {
        return service.parId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpruntVue emprunter(@RequestBody DemandeEmprunt demande) {
        return service.emprunter(demande.isbn(), demande.membre());
    }

    @PostMapping("/{id}/retour")
    public EmpruntVue rendre(@PathVariable long id) {
        return service.rendre(id);
    }

    public record DemandeEmprunt(String isbn, String membre) {
    }
}
