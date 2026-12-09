package fr.exemple.bibliotheque.cloud;

/** Un retour d'emprunt transporte de S3 ou SQS jusqu'a Lambda. */
public record Emprunt(String empruntId, String isbn, String adherent, String retourLe) {

    public Emprunt {
        if (empruntId == null || !empruntId.matches("[A-Z]-\\d{3,}")) {
            throw new IllegalArgumentException("empruntId attendu E-001 : " + empruntId);
        }
        if (isbn == null || !isbn.matches("\\d{13}")) {
            throw new IllegalArgumentException("isbn a 13 chiffres attendu : " + isbn);
        }
        if (adherent == null || adherent.isBlank()) {
            throw new IllegalArgumentException("adherent obligatoire");
        }
    }

    public String cleObjet() {
        return CleObjet.emprunt(empruntId);
    }

    public String cleTraitement() {
        return empruntId + "#" + retourLe;
    }
}
