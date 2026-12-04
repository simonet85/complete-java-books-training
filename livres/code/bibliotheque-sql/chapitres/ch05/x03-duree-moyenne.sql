-- Corrigé, mini-projet 5 : durée moyenne de prêt des emprunts rendus, par genre
SELECT l.genre, ROUND(AVG(e.retour - e.debut), 1) AS jours_en_moyenne, COUNT(*) AS rendus
FROM emprunt e
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
WHERE e.retour IS NOT NULL
GROUP BY l.genre
ORDER BY l.genre;
