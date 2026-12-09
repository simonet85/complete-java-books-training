INSERT INTO livre (isbn, titre, auteur, exemplaires, disponibles) VALUES
  ('9782070612758', 'Le Petit Prince', 'Antoine de Saint-Exupéry', 2, 1),
  ('9780132350884', 'Clean Code', 'Robert C. Martin', 1, 0),
  ('9782221256107', 'Dune', 'Frank Herbert', 2, 2),
  ('9782253039397', 'Le Nom de la rose', 'Umberto Eco', 1, 1);

INSERT INTO membre (id, nom, email, formule, actif) VALUES
  ('A-001', 'Alice Martin', 'alice@exemple.fr', 'STANDARD', TRUE),
  ('A-002', 'Bob Diallo', 'bob@exemple.fr', 'ETUDIANT', TRUE),
  ('A-003', 'Chloé Durand', 'chloe@exemple.fr', 'STANDARD', FALSE);

INSERT INTO emprunt (id, isbn, membre_id, debut, fin_prevue, retour) VALUES
  (1, '9782070612758', 'A-001', '2026-11-01', '2026-11-22', NULL),
  (2, '9780132350884', 'A-002', '2026-11-20', '2026-12-11', NULL),
  (3, '9782221256107', 'A-001', '2026-10-01', '2026-10-22', '2026-10-20');

ALTER TABLE emprunt ALTER COLUMN id RESTART WITH 10;
