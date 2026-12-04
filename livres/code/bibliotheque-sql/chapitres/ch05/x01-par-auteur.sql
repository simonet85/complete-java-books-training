-- Corrigé, exercice 1 : les auteurs présents avec plus d'un livre
SELECT auteur, COUNT(*) AS livres
FROM livre
GROUP BY auteur
HAVING COUNT(*) > 1;
