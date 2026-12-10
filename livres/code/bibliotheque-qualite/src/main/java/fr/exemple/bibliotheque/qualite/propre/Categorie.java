package fr.exemple.bibliotheque.qualite.propre;

/** Categorie de livre et duree de pret associee, en un seul endroit. */
public enum Categorie {

    ROMAN("roman", ReglesPret.DUREE_ROMAN_JOURS),
    ESSAI("essai", ReglesPret.DUREE_ESSAI_JOURS),
    BANDE_DESSINEE("bd", ReglesPret.DUREE_BD_JOURS);

    private final String code;
    private final int dureePretJours;

    Categorie(String code, int dureePretJours) {
        this.code = code;
        this.dureePretJours = dureePretJours;
    }

    public String code() {
        return code;
    }

    public int dureePretJours() {
        return dureePretJours;
    }

    public static Categorie depuis(String code) {
        for (Categorie categorie : values()) {
            if (categorie.code.equals(code)) {
                return categorie;
            }
        }
        throw new IllegalArgumentException("Categorie inconnue : " + code);
    }
}
