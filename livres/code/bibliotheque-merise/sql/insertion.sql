-- 3. Insertion : un nouveau livre, pas encore emprunté, ne peut pas entrer dans la table
-- (num_membre et date_emprunt font partie de la clé : ils ne peuvent pas être vides).
INSERT INTO fiche_emprunt (num_membre, nom_membre, code_barre, isbn, titre, date_emprunt)
VALUES (NULL, NULL, 'EX-0006', '9782253004226', 'Le Comte de Monte-Cristo', NULL);
