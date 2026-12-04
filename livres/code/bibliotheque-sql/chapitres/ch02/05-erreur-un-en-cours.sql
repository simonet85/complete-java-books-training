-- GER-001 (exemplaire 3) est déjà prêté : l'emprunt 12 n'est pas rendu.
INSERT INTO emprunt (exemplaire_id, membre_id, debut, fin_prevue)
VALUES (3, 6, DATE '2026-12-10', DATE '2026-12-31');
