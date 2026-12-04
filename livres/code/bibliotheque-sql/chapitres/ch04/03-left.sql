SELECT l.titre, x.code_barre
FROM livre l
LEFT JOIN exemplaire x ON x.livre_id = l.id
WHERE l.genre = 'poésie'
ORDER BY l.titre;
