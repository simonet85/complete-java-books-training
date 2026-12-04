SELECT (SELECT COUNT(*) FROM livre)                           AS livres,
       (SELECT COUNT(*) FROM exemplaire)                      AS exemplaires,
       (SELECT COUNT(*) FROM membre)                          AS membres,
       (SELECT COUNT(*) FROM emprunt WHERE retour IS NULL)    AS en_cours,
       (SELECT COUNT(*) FROM emprunt e CROSS JOIN horloge h
         WHERE e.retour IS NULL AND e.fin_prevue < h.aujourdhui) AS en_retard,
       (SELECT COUNT(*) FROM reservation WHERE etat = 'EN_ATTENTE') AS reservations
FROM dual;
