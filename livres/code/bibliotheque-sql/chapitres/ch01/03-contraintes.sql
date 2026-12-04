-- Types : P = clé primaire, R = clé étrangère, U = unicité, C = vérification (CHECK)
SELECT constraint_name, constraint_type
FROM user_constraints
WHERE table_name = 'EMPRUNT'
  AND constraint_name NOT LIKE 'SYS%'
ORDER BY constraint_type, constraint_name;
