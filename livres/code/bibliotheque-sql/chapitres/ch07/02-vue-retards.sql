SELECT p.nom, l.titre, v.jours_retard
FROM emprunt_etat v
JOIN exemplaire x ON x.id = v.exemplaire_id
JOIN livre l      ON l.id = x.livre_id
JOIN membre m     ON m.id = v.membre_id
JOIN personne p   ON p.id = m.personne_id
WHERE v.etat = 'EN_RETARD'
ORDER BY v.jours_retard DESC;
