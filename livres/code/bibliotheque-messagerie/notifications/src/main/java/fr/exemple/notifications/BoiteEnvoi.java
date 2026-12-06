package fr.exemple.notifications;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Les notifications « envoyées » (ici : gardées en mémoire, et visibles sur GET /notifications). */
@Component
public class BoiteEnvoi {

    private final List<String> envoyees = new ArrayList<>();

    public synchronized void envoyer(String notification) {
        envoyees.add(notification);
    }

    public synchronized List<String> toutes() {
        return List.copyOf(envoyees);
    }
}
