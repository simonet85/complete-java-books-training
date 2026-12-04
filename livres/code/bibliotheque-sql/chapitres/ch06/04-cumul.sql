SELECT TO_CHAR(debut, 'YYYY-MM') AS mois,
       COUNT(*) AS emprunts,
       SUM(COUNT(*)) OVER (ORDER BY TO_CHAR(debut, 'YYYY-MM')) AS cumul
FROM emprunt
GROUP BY TO_CHAR(debut, 'YYYY-MM')
ORDER BY mois;
