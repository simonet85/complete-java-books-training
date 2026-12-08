package bibliotheque.contrat;

/** La vue d'un livre exposée par le service HTTP et attendue par le client. */
public record LivreVu(String isbn, String titre, String auteur, boolean disponible) {
}
