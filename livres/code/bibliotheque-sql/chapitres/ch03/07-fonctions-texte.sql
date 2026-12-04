SELECT titre, LENGTH(titre) AS longueur, UPPER(auteur) AS auteur
FROM livre
WHERE genre = 'poésie';
