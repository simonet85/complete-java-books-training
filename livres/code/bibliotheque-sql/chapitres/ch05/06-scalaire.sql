SELECT l.titre,
       (SELECT COUNT(*) FROM exemplaire x WHERE x.livre_id = l.id) AS exemplaires
FROM livre l
WHERE l.genre = 'roman'
ORDER BY exemplaires DESC, l.titre;
