-- Version 1 du MCD : EMPRUNTER est une association (0,n – 0,n), sa clé est (num_membre, code_barre).
SET FEEDBACK OFF
INSERT INTO editeur VALUES (1, 'Gallimard');
INSERT INTO livre VALUES ('9782070612758', 'Le Petit Prince', 1943, 1);
INSERT INTO exemplaire VALUES ('EX-0001', 'bon', '9782070612758');
INSERT INTO membre VALUES (101, 'Diallo', 'Awa', NULL, DATE '2025-01-15');
SET FEEDBACK ON
-- Awa emprunte Le Petit Prince en septembre...
INSERT INTO emprunter VALUES (101, 'EX-0001', DATE '2026-09-02', DATE '2026-09-18');
-- ... et veut le relire en décembre.
INSERT INTO emprunter VALUES (101, 'EX-0001', DATE '2026-12-01', NULL);
