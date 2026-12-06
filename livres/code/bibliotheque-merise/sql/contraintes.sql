-- Trois lignes qui contredisent le modèle : la base les refuse.
-- Un exemplaire d'un livre qui n'existe pas
INSERT INTO exemplaire VALUES ('EX-0099', 'bon', '9780000000000');
-- Un livre sans titre
INSERT INTO livre (isbn, annee, num_editeur) VALUES ('9782253004226', 1844, 2);
-- Un second membre numéro 101
INSERT INTO membre VALUES (101, 'Koné', 'Ali', NULL, DATE '2026-11-01', NULL);
