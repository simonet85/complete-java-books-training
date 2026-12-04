SELECT p.nom, p.email, l.titre,
       h.aujourdhui - e.fin_prevue          AS jours_retard,
       (h.aujourdhui - e.fin_prevue) * 0.50 AS penalite
FROM emprunt e
CROSS JOIN horloge h
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
JOIN membre m     ON m.id = e.membre_id
JOIN personne p   ON p.id = m.personne_id
WHERE e.retour IS NULL AND e.fin_prevue < h.aujourdhui
ORDER BY jours_retard DESC;
