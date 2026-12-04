UPDATE emprunt
SET retour = DATE '2026-12-10'
WHERE id = 8;

SELECT id, fin_prevue, retour FROM emprunt WHERE id = 8;

COMMIT;
