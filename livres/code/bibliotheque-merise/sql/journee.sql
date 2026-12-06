-- Le 10 novembre, Fatou (104) emprunte EX-0006 (Le Petit Prince)
SET FEEDBACK OFF
EXEC emprunter(104, 'EX-0006', DATE '2026-11-10')
-- Le 1er décembre, Koffi (102) réserve Le Petit Prince
INSERT INTO reserver VALUES (102, '9782070612758', DATE '2026-12-01');
-- Le 5 décembre, Fatou rend son livre, puis veut en emprunter un autre
EXEC rendre('EX-0006', DATE '2026-12-05')
EXEC emprunter(104, 'EX-0007', DATE '2026-12-05')
EXEC payer(1, DATE '2026-12-05')
EXEC emprunter(104, 'EX-0007', DATE '2026-12-05')
-- Le Petit Prince est de nouveau en rayon : Fatou le voudrait, Koffi l'avait réservé
EXEC emprunter(104, 'EX-0006', DATE '2026-12-05')
EXEC emprunter(102, 'EX-0006', DATE '2026-12-05')
SET FEEDBACK ON
SELECT * FROM penalite;
