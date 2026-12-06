package fr.exemple.assistant.recommandation;

import fr.exemple.assistant.catalogue.Catalogue;
import fr.exemple.assistant.question.Demande;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Chapitre 3 : une réponse structurée (Conseil), vérifiée avant d'être renvoyée. */
@RestController
public class RecommandationController {

    private static final Logger LOG = LoggerFactory.getLogger(RecommandationController.class);

    private final ChatClient bibliothecaire;
    private final Catalogue catalogue;
    private final Resource gabarit;

    RecommandationController(ChatClient bibliothecaire, Catalogue catalogue,
                             @Value("classpath:prompts/recommandation.st") Resource gabarit) {
        this.bibliothecaire = bibliothecaire;
        this.catalogue = catalogue;
        this.gabarit = gabarit;
    }

    @PostMapping("/recommandations")
    public Conseil recommander(@Valid @RequestBody Demande demande) {
        String liste = catalogue.tous().stream()
                .map(l -> l.isbn() + " | " + l.titre() + " | " + l.auteur() + " | " + l.genre() + " | " + l.resume())
                .collect(Collectors.joining("\n"));
        Conseil conseil = bibliothecaire.prompt()
                .user(u -> u.text(gabarit, StandardCharsets.UTF_8).param("catalogue", liste).param("gout", demande.texte()))
                .call()
                .entity(Conseil.class);
        // un modèle peut se tromper : on ne garde que les ISBN qui existent vraiment
        List<Conseil.Recommandation> verifiees = conseil.livres().stream()
                .filter(r -> {
                    boolean existe = catalogue.parIsbn(r.isbn()).isPresent();
                    if (!existe) {
                        LOG.warn("recommandation écartée : ISBN inconnu {} ({})", r.isbn(), r.titre());
                    }
                    return existe;
                })
                .toList();
        return new Conseil(verifiees);
    }
}
