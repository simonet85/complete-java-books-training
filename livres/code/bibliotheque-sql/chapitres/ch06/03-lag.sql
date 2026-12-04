SELECT exemplaire_id, debut, retour,
       LAG(retour) OVER (PARTITION BY exemplaire_id ORDER BY debut) AS retour_precedent,
       debut - LAG(retour) OVER (PARTITION BY exemplaire_id ORDER BY debut) AS jours_sur_etagere
FROM emprunt
WHERE exemplaire_id IN (3, 7, 11)
ORDER BY exemplaire_id, debut;
