-- Corrigé, mini-projet 4 : les réservations, avec le nom du membre et le titre
SELECT p.nom, l.titre, r.date_reservation, r.etat
FROM reservation r
JOIN membre m   ON m.id = r.membre_id
JOIN personne p ON p.id = m.personne_id
JOIN livre l    ON l.id = r.livre_id
ORDER BY r.date_reservation;
