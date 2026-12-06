---
name: revue
description: Relit les changements non commités du projet bibliothèque selon les règles de l'équipe. À utiliser quand on demande une revue avant un commit.
---

# Revue d'un changement

1. Lis le changement avec `git diff` (et `git status --short` pour les fichiers nouveaux, à lire aussi).
2. Vérifie chaque point, sans modifier aucun fichier :
   - les règles de `CLAUDE.md` s'il existe ;
   - les cas limites : le jour même, zéro, le maximum, un adhérent ou un livre inconnu ;
   - un test pour chaque nouvelle règle, et des tests qui ne sont pas affaiblis ;
   - les montants : jamais de `double` pour de l'argent.
3. Réponds par un tableau `| Gravité | Fichier | Remarque |` (gravité : bloquant, à corriger, détail), au plus huit lignes, puis une phrase de verdict : « prêt à commiter » ou « à reprendre ».
