-- Un état qui n'est pas dans la liste, puis un retour avant l'emprunt
INSERT INTO exemplaire VALUES ('EX-0008', 'cassé', '9782070612758');
UPDATE emprunt SET date_retour = DATE '2026-08-01' WHERE num_emprunt = 3;
