
## Règles de l'équipe

- Après chaque modification du code, lancer `mvn -q test` ; ne jamais annoncer un travail fini si un test échoue.
- Ne jamais modifier un test existant pour le faire passer : signaler le problème à la place.
- Les dates viennent toujours d'un paramètre `LocalDate` ; jamais de `LocalDate.now()` dans `src/main` (les tests doivent pouvoir choisir le jour).
- Une règle de prêt non respectée lève `EmpruntImpossibleException`, avec un message en français, lisible par l'accueil.
- Chaque méthode publique ajoutée a un commentaire Javadoc d'une ligne, en français.
- Ne pas ajouter de dépendance au `pom.xml` sans le demander.
