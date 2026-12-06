package fr.exemple.bibliotheque.catalogue;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Traduit un Isbn en VARCHAR2 et inversement ; autoApply : pour tous les attributs de type Isbn. */
@Converter(autoApply = true)
public class IsbnConverter implements AttributeConverter<Isbn, String> {

    @Override
    public String convertToDatabaseColumn(Isbn isbn) {
        return isbn == null ? null : isbn.valeur();
    }

    @Override
    public Isbn convertToEntityAttribute(String valeur) {
        return valeur == null ? null : new Isbn(valeur);
    }
}
