SELECT l.titre, COUNT(*) AS emprunts,
       RANK()       OVER (ORDER BY COUNT(*) DESC) AS rang,
       DENSE_RANK() OVER (ORDER BY COUNT(*) DESC) AS rang_dense
FROM emprunt e
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
GROUP BY l.titre
ORDER BY emprunts DESC, l.titre;
