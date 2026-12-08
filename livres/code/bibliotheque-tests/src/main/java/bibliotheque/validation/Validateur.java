package bibliotheque.validation;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** Mini Bean Validation par réflexion (chapitre 5). Marche aussi sur les records. */
public final class Validateur {

    private Validateur() { }

    public static List<String> valider(Object objet) {
        List<String> erreurs = new ArrayList<>();
        for (Field champ : objet.getClass().getDeclaredFields()) {
            Object valeur = lire(champ, objet);
            if (champ.isAnnotationPresent(Obligatoire.class)
                    && (valeur == null || valeur instanceof String s && s.isBlank())) {
                erreurs.add(champ.getName() + " est obligatoire");
            }
            Longueur lg = champ.getAnnotation(Longueur.class);
            if (lg != null && valeur instanceof String s && s.length() > lg.max()) {
                erreurs.add(champ.getName() + " dépasse " + lg.max() + " caractères");
            }
        }
        return erreurs;
    }

    private static Object lire(Field champ, Object objet) {
        try {
            champ.setAccessible(true);
            return champ.get(objet);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Champ illisible : " + champ.getName(), e);
        }
    }
}
