SELECT id, debut, fin_prevue, retour
FROM emprunt
WHERE retour IS NULL
ORDER BY fin_prevue;
