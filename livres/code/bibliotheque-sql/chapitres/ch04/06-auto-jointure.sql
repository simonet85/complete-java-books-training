SELECT a.titre AS livre_1, b.titre AS livre_2, a.auteur
FROM livre a
JOIN livre b ON b.auteur = a.auteur AND b.id > a.id;
