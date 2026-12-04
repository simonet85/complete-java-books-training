INSERT INTO livre (id, isbn, titre, auteur, genre, annee)
VALUES (50, '9782000000501', 'Livre de démonstration', 'Anonyme', 'roman', 2026);
INSERT INTO exemplaire (code_barre, livre_id) VALUES ('DEM-001', 50);
INSERT INTO exemplaire (code_barre, livre_id) VALUES ('DEM-002', 50);
SELECT COUNT(*) AS exemplaires FROM exemplaire WHERE livre_id = 50;

DELETE FROM livre WHERE id = 50;
SELECT COUNT(*) AS exemplaires FROM exemplaire WHERE livre_id = 50;
