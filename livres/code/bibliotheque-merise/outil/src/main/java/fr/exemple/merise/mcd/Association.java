package fr.exemple.merise.mcd;

import java.util.List;

/** Une association : un nom (un verbe), ses pattes, et ses propriétés éventuelles. */
public record Association(String nom, List<Patte> pattes, List<Propriete> proprietes) {
}
