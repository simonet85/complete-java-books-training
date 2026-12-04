SELECT genre, COUNT(*) AS livres, MIN(annee) AS plus_ancien
FROM livre
GROUP BY genre
ORDER BY livres DESC;
