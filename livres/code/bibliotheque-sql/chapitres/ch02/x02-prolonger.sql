-- Corrigé, exercice 3 : prolonger de 7 jours l'emprunt 10, en cours
UPDATE emprunt
SET fin_prevue = fin_prevue + 7
WHERE id = 10 AND retour IS NULL;

SELECT id, debut, fin_prevue FROM emprunt WHERE id = 10;
ROLLBACK;
