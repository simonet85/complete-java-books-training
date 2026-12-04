SELECT x.code_barre, l.titre
FROM exemplaire x
JOIN livre l ON l.id = x.livre_id
WHERE l.genre = 'conte'
ORDER BY x.code_barre;
