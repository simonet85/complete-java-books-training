package fr.exemple.merise.mcd;

/**
 * Une patte d'association : l'entité reliée, ses cardinalités (minimum 0 ou 1, maximum 1 ou n)
 * et, si besoin, un rôle (obligatoire quand une association relie deux fois la même entité).
 */
public record Patte(String entite, String min, String max, String role) {

    /** Lit « - ENTITE 0,n » ou « - ENTITE 0,1 role ». */
    static Patte lire(String ligne) {
        String[] mots = ligne.trim().substring(1).trim().split("\\s+");
        if (mots.length < 2 || mots.length > 3 || !mots[1].contains(",")) {
            throw new IllegalArgumentException("patte mal écrite : « " + ligne.trim()
                    + " » (attendu : - ENTITE min,max [rôle])");
        }
        String[] card = mots[1].split(",");
        return new Patte(mots[0], card[0], card[1], mots.length == 3 ? mots[2] : null);
    }

    public boolean maxUn() {
        return max.equals("1");
    }

    public boolean minUn() {
        return min.equals("1");
    }

    public String cardinalites() {
        return min + "," + max;
    }
}
