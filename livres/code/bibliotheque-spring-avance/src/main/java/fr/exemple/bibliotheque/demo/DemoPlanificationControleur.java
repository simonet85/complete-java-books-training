package fr.exemple.bibliotheque.demo;

import java.time.Duration;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.exemple.bibliotheque.planification.TacheRetards;
import fr.exemple.bibliotheque.planification.VerrouRedis;

@RestController
@RequestMapping("/demo/planification")
@Profile("!test")
public class DemoPlanificationControleur {

    private final TacheRetards tache;
    private final VerrouRedis verrou;

    public DemoPlanificationControleur(TacheRetards tache, VerrouRedis verrou) {
        this.tache = tache;
        this.verrou = verrou;
    }

    @GetMapping
    public TacheRetards.TacheVue etat() {
        return tache.vue();
    }

    @PostMapping("/verrou")
    public BilanVerrou testerVerrou() {
        String cle = "biblio:verrou:demo";
        String premier = verrou.acquerir(cle, Duration.ofSeconds(5));
        String second = verrou.acquerir(cle, Duration.ofSeconds(5));
        boolean libere = premier != null && verrou.liberer(cle, premier);
        if (second != null) {
            verrou.liberer(cle, second);
        }
        return new BilanVerrou(premier != null, second != null, libere);
    }

    public record BilanVerrou(boolean premierAcquis, boolean secondAcquis, boolean libere) {
    }
}
