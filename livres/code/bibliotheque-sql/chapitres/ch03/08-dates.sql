SELECT id,
       debut,
       fin_prevue - debut             AS duree,
       TO_CHAR(debut, 'DD/MM/YYYY')   AS debut_fr,
       ADD_MONTHS(debut, 1)           AS un_mois_apres
FROM emprunt
WHERE id <= 3;
