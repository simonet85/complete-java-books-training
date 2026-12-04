package fr.exemple.bibliotheque.membre;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Les données partagées vivent dans un bean @ApplicationScoped, pas dans la ressource REST. */
@ApplicationScoped
public class RegistreMembres {

    private final Map<Long, Membre> membres = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Membre> tous() {
        return List.copyOf(membres.values());
    }

    public Optional<Membre> trouver(long id) {
        return Optional.ofNullable(membres.get(id));
    }

    public Membre inscrire(String nom, String email) {
        Membre m = new Membre(sequence.incrementAndGet(), nom, email);
        membres.put(m.id(), m);
        return m;
    }
}
