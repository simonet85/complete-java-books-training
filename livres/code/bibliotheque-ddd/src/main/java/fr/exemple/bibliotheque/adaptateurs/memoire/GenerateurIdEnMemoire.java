package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.GenerateurId;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;

import java.util.concurrent.atomic.AtomicLong;

public final class GenerateurIdEnMemoire implements GenerateurId {

    private final AtomicLong sequence = new AtomicLong();

    @Override
    public EmpruntId prochainEmprunt() {
        return EmpruntId.de(sequence.incrementAndGet());
    }
}
