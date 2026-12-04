SELECT COUNT(*)      AS emprunts,
       COUNT(retour) AS rendus,
       MIN(debut)    AS premier,
       MAX(debut)    AS dernier
FROM emprunt;
