package fr.exemple.bibliotheque.exercices;

import fr.exemple.bibliotheque.livre.Livre;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

/** Mini-projet 5 : un avis de lecteur, rattaché à un livre. */
@Entity
public class Avis extends PanacheEntity {

    @ManyToOne(optional = false)
    public Livre livre;

    public int note;

    public String commentaire;
}
