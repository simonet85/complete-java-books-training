SELECT e.id,
       e.fin_prevue,
       NVL(TO_CHAR(e.retour), 'pas rendu') AS retour,
       CASE
           WHEN e.retour IS NOT NULL   THEN 'RENDU'
           WHEN e.fin_prevue < h.aujourdhui THEN 'EN_RETARD'
           ELSE 'EN_COURS'
       END AS etat
FROM emprunt e CROSS JOIN horloge h
ORDER BY e.id;
