-- Corrigé, mini-projet 3 : jours de retard de chaque emprunt (0 si à l'heure)
SELECT e.id,
       GREATEST(0, NVL(e.retour, h.aujourdhui) - e.fin_prevue) AS jours_retard
FROM emprunt e CROSS JOIN horloge h
ORDER BY jours_retard DESC, e.id
FETCH FIRST 5 ROWS ONLY;
