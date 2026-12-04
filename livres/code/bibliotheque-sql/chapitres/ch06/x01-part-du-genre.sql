-- Corrigé, exercice 2 : part de chaque genre dans le catalogue, en pourcentage
SELECT genre, COUNT(*) AS livres,
       ROUND(100 * COUNT(*) / SUM(COUNT(*)) OVER (), 1) AS pourcentage
FROM livre
GROUP BY genre
ORDER BY livres DESC;
