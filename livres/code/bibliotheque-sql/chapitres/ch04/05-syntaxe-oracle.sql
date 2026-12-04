-- Même requête que 03-left, avec l'ancienne notation Oracle (+)
SELECT l.titre, x.code_barre
FROM livre l, exemplaire x
WHERE x.livre_id (+) = l.id
  AND l.genre = 'poésie'
ORDER BY l.titre;
