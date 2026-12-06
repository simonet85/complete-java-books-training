package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.catalogue.Isbn;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;

/** Texte saisi ↔ Isbn, pour tout champ de type Isbn ; un ISBN invalide devient un message d'erreur. */
@FacesConverter(forClass = Isbn.class)
public class IsbnConvertisseur implements Converter<Isbn> {

    @Override
    public Isbn getAsObject(FacesContext contexte, UIComponent champ, String texte) {
        if (texte == null || texte.isBlank()) {
            return null;                                   // « required » s'en occupe
        }
        try {
            return new Isbn(texte.strip());
        } catch (IllegalArgumentException e) {             // la règle est dans le record Isbn
            throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "ISBN invalide", "Un ISBN compte 13 chiffres, sans tirets."));
        }
    }

    @Override
    public String getAsString(FacesContext contexte, UIComponent champ, Isbn isbn) {
        return isbn == null ? "" : isbn.valeur();
    }
}
