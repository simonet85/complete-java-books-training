package fr.exemple.notifications;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationsController {

    private final BoiteEnvoi boite;

    NotificationsController(BoiteEnvoi boite) {
        this.boite = boite;
    }

    @GetMapping("/notifications")
    public List<String> toutes() {
        return boite.toutes();
    }
}
