SELECT l.genre,
       COUNT(DISTINCT x.id) AS exemplaires,
       COUNT(e.id)          AS emprunts,
       ROUND(COUNT(e.id) / NULLIF(COUNT(DISTINCT x.id), 0), 2) AS emprunts_par_exemplaire
FROM livre l
LEFT JOIN exemplaire x ON x.livre_id = l.id
LEFT JOIN emprunt e    ON e.exemplaire_id = x.id
GROUP BY l.genre
ORDER BY emprunts_par_exemplaire DESC NULLS LAST;
