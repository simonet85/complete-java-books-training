SELECT p.nom, l.titre, e.fin_prevue
FROM emprunt e
JOIN exemplaire x ON x.id = e.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
JOIN membre m     ON m.id = e.membre_id
JOIN personne p   ON p.id = m.personne_id
WHERE e.retour IS NULL
ORDER BY e.fin_prevue;
