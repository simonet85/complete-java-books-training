-- Le modèle répond-il aux questions de la bibliothèque ?
-- 1. Les emprunts en cours : qui, quel livre, depuis quand
SELECT m.prenom_membre || ' ' || m.nom_membre AS membre, l.titre, e.date_emprunt
  FROM emprunt e
  JOIN membre m     ON m.num_membre = e.num_membre
  JOIN exemplaire x ON x.code_barre = e.code_barre
  JOIN livre l      ON l.isbn = x.isbn
 WHERE e.date_retour IS NULL
 ORDER BY e.date_emprunt;

-- 2. Les enfants et leur responsable (l'association réflexive)
SELECT e.prenom_membre AS enfant, r.prenom_membre || ' ' || r.nom_membre AS responsable
  FROM membre e JOIN membre r ON r.num_membre = e.num_membre_responsable;

-- 3. Les livres sans aucun exemplaire : le MCD dit « 1,n », la base l'a pourtant accepté
SELECT l.isbn, l.titre FROM livre l
 WHERE NOT EXISTS (SELECT 1 FROM exemplaire x WHERE x.isbn = l.isbn);
