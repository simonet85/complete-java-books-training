-- Données de démonstration. Les ISBN sont donnés à titre d'exemple.
-- Dates fixes : « aujourd'hui » est le 10 décembre 2026 (table horloge).
INSERT INTO horloge (aujourdhui) VALUES (DATE '2026-12-10');

INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (1, '9782070360024', 'L''Étranger', 'Albert Camus', 'roman', 1942);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (2, '9782253004226', 'Germinal', 'Émile Zola', 'roman', 1885);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (3, '9782070408504', 'Candide', 'Voltaire', 'conte', 1759);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (4, '9782070413119', 'Le Petit Prince', 'Antoine de Saint-Exupéry', 'conte', 1943);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (5, '9782000000051', 'Les Misérables', 'Victor Hugo', 'roman', 1862);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (6, '9782000000068', 'La Peste', 'Albert Camus', 'roman', 1947);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (7, '9782000000075', 'L''Enfant noir', 'Camara Laye', 'roman', 1953);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (8, '9782000000082', 'Les Soleils des indépendances', 'Ahmadou Kourouma', 'roman', 1968);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (9, '9782000000099', 'Une si longue lettre', 'Mariama Bâ', 'roman', 1979);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (10, '9782000000105', 'Les Contes d''Amadou Koumba', 'Birago Diop', 'conte', 1947);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (11, '9782000000112', 'Les Fleurs du mal', 'Charles Baudelaire', 'poésie', 1857);
INSERT INTO livre (id, isbn, titre, auteur, genre, annee) VALUES (12, '9782000000129', 'Cahier d''un retour au pays natal', 'Aimé Césaire', 'poésie', 1939);

INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (1, 'ETR-001', 1);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (2, 'ETR-002', 1);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (3, 'GER-001', 2);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (4, 'GER-002', 2);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (5, 'GER-003', 2);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (6, 'CAN-001', 3);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (7, 'PPR-001', 4);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (8, 'PPR-002', 4);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (9, 'MIS-001', 5);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (10, 'PES-001', 6);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (11, 'ENF-001', 7);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (12, 'ENF-002', 7);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (13, 'SOL-001', 8);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (14, 'LET-001', 9);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (15, 'AMA-001', 10);
INSERT INTO exemplaire (id, code_barre, livre_id) VALUES (16, 'CAH-001', 12);

INSERT INTO personne (id, nom, email) VALUES (1, 'Awa Koné', 'awa@exemple.fr');
INSERT INTO personne (id, nom, email) VALUES (2, 'Koffi Yao', 'koffi@exemple.fr');
INSERT INTO personne (id, nom, email) VALUES (3, 'Aminata Diallo', 'aminata@exemple.fr');
INSERT INTO personne (id, nom, email) VALUES (4, 'Jean Kouassi', 'jean@exemple.fr');
INSERT INTO personne (id, nom, email) VALUES (5, 'Fatou Traoré', 'fatou@exemple.fr');
INSERT INTO personne (id, nom, email) VALUES (6, 'Moussa Bamba', 'moussa@exemple.fr');
INSERT INTO personne (id, nom, email) VALUES (7, 'Marie Konan', 'marie@exemple.fr');
INSERT INTO personne (id, nom, email) VALUES (8, 'Paul N''Guessan', 'paul@exemple.fr');

INSERT INTO membre (id, numero_carte, personne_id, adhesion) VALUES (1, 'C-001', 1, DATE '2025-01-15');
INSERT INTO membre (id, numero_carte, personne_id, adhesion) VALUES (2, 'C-002', 2, DATE '2025-03-02');
INSERT INTO membre (id, numero_carte, personne_id, adhesion) VALUES (3, 'C-003', 3, DATE '2025-09-10');
INSERT INTO membre (id, numero_carte, personne_id, adhesion) VALUES (4, 'C-004', 4, DATE '2026-02-20');
INSERT INTO membre (id, numero_carte, personne_id, adhesion) VALUES (5, 'C-005', 5, DATE '2026-06-05');
INSERT INTO membre (id, numero_carte, personne_id, adhesion) VALUES (6, 'C-006', 6, DATE '2026-11-28');

-- Awa Koné est aussi bibliothécaire : une personne, deux rôles.
INSERT INTO bibliothecaire (id, matricule, personne_id) VALUES (1, 'B-01', 7);
INSERT INTO bibliothecaire (id, matricule, personne_id) VALUES (2, 'B-02', 1);

INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (1, 3, 1, DATE '2026-09-01', DATE '2026-09-22', DATE '2026-09-20');
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (2, 7, 2, DATE '2026-09-05', DATE '2026-09-26', DATE '2026-10-01');
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (3, 11, 3, DATE '2026-09-15', DATE '2026-10-06', DATE '2026-10-06');
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (4, 1, 1, DATE '2026-10-01', DATE '2026-10-22', DATE '2026-10-20');
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (5, 9, 4, DATE '2026-10-10', DATE '2026-10-31', DATE '2026-11-12');
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (6, 3, 2, DATE '2026-10-15', DATE '2026-11-05', DATE '2026-11-03');
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (7, 14, 3, DATE '2026-11-02', DATE '2026-11-23', NULL);
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (8, 4, 1, DATE '2026-11-10', DATE '2026-12-01', NULL);
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (9, 7, 5, DATE '2026-11-15', DATE '2026-12-06', NULL);
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (10, 13, 2, DATE '2026-11-20', DATE '2026-12-11', NULL);
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (11, 6, 4, DATE '2026-11-25', DATE '2026-12-16', NULL);
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (12, 3, 3, DATE '2026-12-01', DATE '2026-12-22', NULL);
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (13, 5, 5, DATE '2026-12-02', DATE '2026-12-23', NULL);
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (14, 11, 1, DATE '2026-12-05', DATE '2026-12-26', NULL);
INSERT INTO emprunt (id, exemplaire_id, membre_id, debut, fin_prevue, retour) VALUES (15, 16, 4, DATE '2026-12-08', DATE '2026-12-29', DATE '2026-12-09');

INSERT INTO reservation (id, membre_id, livre_id, date_reservation, etat, limite_retrait) VALUES (1, 4, 2, DATE '2026-12-03', 'EN_ATTENTE', NULL);
INSERT INTO reservation (id, membre_id, livre_id, date_reservation, etat, limite_retrait) VALUES (2, 2, 2, DATE '2026-12-06', 'EN_ATTENTE', NULL);
INSERT INTO reservation (id, membre_id, livre_id, date_reservation, etat, limite_retrait) VALUES (3, 3, 5, DATE '2026-11-01', 'HONOREE', DATE '2026-11-19');
INSERT INTO reservation (id, membre_id, livre_id, date_reservation, etat, limite_retrait) VALUES (4, 5, 6, DATE '2026-11-20', 'ANNULEE', NULL);
INSERT INTO reservation (id, membre_id, livre_id, date_reservation, etat, limite_retrait) VALUES (5, 1, 4, DATE '2026-12-07', 'DISPONIBLE', DATE '2026-12-14');

COMMIT;
