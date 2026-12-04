-- Corrigé, exercice 2 : les titres de plus de 20 caractères, en majuscules
SELECT UPPER(titre) AS titre, LENGTH(titre) AS longueur
FROM livre
WHERE LENGTH(titre) > 20
ORDER BY longueur DESC;
