package fr.exemple.bibliotheque.catalogue;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.exemple.bibliotheque.livre.LivreVue;

@RestController
@RequestMapping("/livres")
public class CatalogueControleur {

    private final CatalogueService catalogue;

    public CatalogueControleur(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    public List<LivreVue> tous() {
        return catalogue.tous();
    }

    @GetMapping("/{isbn}")
    public LivreVue parIsbn(@PathVariable String isbn) {
        return catalogue.parIsbn(isbn);
    }
}
