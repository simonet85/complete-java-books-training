package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

/** Le registre qui choisit un créateur sans exposer les classes concrètes. */
public final class FabriqueNotifications {

    private final Map<TypeNotification, CreateurNotification> createurs =
            new EnumMap<>(TypeNotification.class);

    public FabriqueNotifications() {
        createurs.put(TypeNotification.CONFIRMATION, new CreateurConfirmation());
        createurs.put(TypeNotification.RAPPEL, new CreateurRappel());
        createurs.put(TypeNotification.RETOUR, new CreateurRetour());
    }

    public Notification creer(TypeNotification type, Emprunt emprunt, LocalDate date) {
        CreateurNotification createur = createurs.get(type);
        if (createur == null) {
            throw new IllegalArgumentException("type sans créateur : " + type);
        }
        return createur.produire(emprunt, date);
    }
}
