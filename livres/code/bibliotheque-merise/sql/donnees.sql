-- Les données de la bibliothèque (version 2 du MCD). Inventées pour ce livre.
SET FEEDBACK OFF
INSERT INTO editeur VALUES (1, 'Gallimard');
INSERT INTO editeur VALUES (2, 'Le Livre de Poche');

INSERT INTO auteur VALUES (1, 'Saint-Exupéry', 'Antoine de');
INSERT INTO auteur VALUES (2, 'Hugo', 'Victor');
INSERT INTO auteur VALUES (3, 'Verne', 'Jules');

INSERT INTO livre VALUES ('9782070612758', 'Le Petit Prince', 1943, 1);
INSERT INTO livre VALUES ('9782253096337', 'Les Misérables', 1862, 2);
INSERT INTO livre VALUES ('9782070409228', 'Les Misérables', 1862, 1);
INSERT INTO livre VALUES ('9782253010692', 'Vingt mille lieues sous les mers', 1870, 2);
INSERT INTO livre VALUES ('9782253009689', 'Notre-Dame de Paris', 1831, 2);

INSERT INTO ecrire VALUES ('9782070612758', 1);
INSERT INTO ecrire VALUES ('9782253096337', 2);
INSERT INTO ecrire VALUES ('9782070409228', 2);
INSERT INTO ecrire VALUES ('9782253010692', 3);
INSERT INTO ecrire VALUES ('9782253009689', 2);

INSERT INTO exemplaire VALUES ('EX-0001', 'bon',    '9782070612758');
INSERT INTO exemplaire VALUES ('EX-0002', 'bon',    '9782253096337');
INSERT INTO exemplaire VALUES ('EX-0003', 'abîmé',  '9782253010692');
INSERT INTO exemplaire VALUES ('EX-0005', 'bon',    '9782253009689');
INSERT INTO exemplaire VALUES ('EX-0006', 'neuf',   '9782070612758');
INSERT INTO exemplaire VALUES ('EX-0007', 'neuf',   '9782253010692');

-- Moussa (103), un enfant, a pour responsable Awa (101)
INSERT INTO membre VALUES (101, 'Diallo',  'Awa',    '0701020304', DATE '2025-01-15', NULL);
INSERT INTO membre VALUES (102, 'Kouassi', 'Koffi',  '0505060708', DATE '2025-03-02', NULL);
INSERT INTO membre VALUES (103, 'Diallo',  'Moussa', NULL,         DATE '2025-09-10', 101);
INSERT INTO membre VALUES (104, 'Traoré',  'Fatou',  '0708091011', DATE '2026-02-20', NULL);

INSERT INTO emprunt VALUES (1, DATE '2026-09-02', DATE '2026-09-18', 101, 'EX-0001');
INSERT INTO emprunt VALUES (2, DATE '2026-09-02', DATE '2026-09-25', 102, 'EX-0002');
INSERT INTO emprunt VALUES (3, DATE '2026-09-05', NULL,              103, 'EX-0003');
INSERT INTO emprunt VALUES (4, DATE '2026-09-20', NULL,              104, 'EX-0001');
INSERT INTO emprunt VALUES (5, DATE '2026-09-21', NULL,              102, 'EX-0005');
INSERT INTO emprunt VALUES (6, DATE '2026-12-01', NULL,              101, 'EX-0002');
COMMIT;
SET FEEDBACK ON
SELECT (SELECT COUNT(*) FROM livre) AS livres, (SELECT COUNT(*) FROM exemplaire) AS exemplaires,
       (SELECT COUNT(*) FROM membre) AS membres, (SELECT COUNT(*) FROM emprunt) AS emprunts
  FROM dual;
