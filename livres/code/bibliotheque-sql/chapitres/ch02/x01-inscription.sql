-- Corrigé, mini-projet 2 : inscrire Paul N'Guessan comme membre, dans une transaction
INSERT INTO membre (numero_carte, personne_id, adhesion)
VALUES ('C-007', 8, DATE '2026-12-10');

SELECT m.numero_carte, p.nom
FROM membre m JOIN personne p ON p.id = m.personne_id
WHERE m.numero_carte = 'C-007';

COMMIT;
