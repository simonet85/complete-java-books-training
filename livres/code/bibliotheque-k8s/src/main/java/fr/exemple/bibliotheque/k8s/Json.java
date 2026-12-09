package fr.exemple.bibliotheque.k8s;

/** Le strict nécessaire pour produire du JSON sans dépendance. */
public final class Json {

    private Json() {
    }

    public static String chaine(String valeur) {
        if (valeur == null) {
            return "null";
        }
        StringBuilder sortie = new StringBuilder(valeur.length() + 2).append('"');
        for (char c : valeur.toCharArray()) {
            switch (c) {
                case '"' -> sortie.append("\\\"");
                case '\\' -> sortie.append("\\\\");
                case '\n' -> sortie.append("\\n");
                case '\r' -> sortie.append("\\r");
                case '\t' -> sortie.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sortie.append(String.format("\\u%04x", (int) c));
                    } else {
                        sortie.append(c);
                    }
                }
            }
        }
        return sortie.append('"').toString();
    }

    public static String objet(String... clesEtValeurs) {
        if (clesEtValeurs.length % 2 != 0) {
            throw new IllegalArgumentException("il faut une valeur pour chaque clé");
        }
        StringBuilder sortie = new StringBuilder("{");
        for (int i = 0; i < clesEtValeurs.length; i += 2) {
            if (i > 0) {
                sortie.append(',');
            }
            sortie.append(chaine(clesEtValeurs[i])).append(':').append(clesEtValeurs[i + 1]);
        }
        return sortie.append('}').toString();
    }
}
