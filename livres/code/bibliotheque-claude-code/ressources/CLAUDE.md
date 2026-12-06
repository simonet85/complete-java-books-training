# CLAUDE.md

Projet Maven, Java 17, JUnit 5 : le cœur de la bibliothèque (paquet `fr.exemple.bibliotheque`).

## Commandes

- Tous les tests : `mvn -q test` (aucune sortie = tout passe)
- Une classe de test : `mvn -q test -Dtest=BibliothequeTest`

## Architecture

- `Bibliotheque` porte toutes les règles de prêt (`emprunter`, `rendre`, `prolonger`...) et tout l'état.
- `Emprunt` connaît ses dates ; `Livre` et `Adherent` sont des records.
- Une règle non respectée lève `EmpruntImpossibleException`.

## Règles de l'équipe

- Code, commentaires, messages et tests en français.
- Après chaque modification du code, lancer `mvn -q test` ; ne jamais annoncer un travail fini si un test échoue.
- Ne jamais modifier un test existant pour le faire passer : signaler le problème et demander.
- Les dates viennent toujours d'un paramètre `LocalDate` ; jamais de `LocalDate.now()` dans `src/main`.
- Les montants d'argent sont en centimes, dans un `long` ; jamais de `double`.
- Chaque méthode publique ajoutée a un commentaire Javadoc d'une ligne, en français.
- Ne pas ajouter de dépendance au `pom.xml` sans le demander.
