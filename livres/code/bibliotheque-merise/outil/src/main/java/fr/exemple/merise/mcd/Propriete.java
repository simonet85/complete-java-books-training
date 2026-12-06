package fr.exemple.merise.mcd;

/** Une propriété d'entité ou d'association : son nom, son type Oracle, et deux marques. */
public record Propriete(String nom, String type, boolean obligatoire, boolean identifiant) {

    /** Lit « *nom TYPE » (identifiant) ou « nom TYPE ? » (facultative). */
    static Propriete lire(String ligne) {
        String[] mots = ligne.trim().split("\\s+");
        if (mots.length < 2 || mots.length > 3 || (mots.length == 3 && !mots[2].equals("?"))) {
            throw new IllegalArgumentException("propriété mal écrite : « " + ligne.trim()
                    + " » (attendu : nom TYPE, avec * devant un identifiant, ? après une propriété facultative)");
        }
        boolean identifiant = mots[0].startsWith("*");
        String nom = identifiant ? mots[0].substring(1) : mots[0];
        return new Propriete(nom, mots[1], mots.length == 2, identifiant);
    }
}
