package fr.exemple.assistant.catalogue;

/** Un livre du catalogue. Le résumé sert à l'assistant pour conseiller les lecteurs. */
public record Livre(String isbn, String titre, String auteur, String genre, int annee,
                    String resume, boolean disponible) { }
