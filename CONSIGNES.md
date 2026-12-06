# Consignes pour reprendre la série sur un autre poste

Ce fichier sert de point de reprise : état du dépôt, méthode à respecter, installation du poste, et plan du prochain tome. Le détail de chaque tome reste dans `README.md`.

## Où en est la série

- Tomes 0 à 14 et un hors-série « Programmer avec un assistant IA (Claude Code) » : **tous écrits**.
- Tomes 1 à 4 validés ; tomes 0 et 5 à 14 et hors-série **écrits, à valider** (leurs PDF sont dans `livres/`).
- Dépôt : `https://github.com/simonet85/complete-java-books-training.git`, branche `main`.
- Tout est poussé : 16 PDF suivis par Git (dont `Programmer_avec_Claude_Code.pdf`), `README.md` et `index.html` à jour.
- Les `.html` des livres ne sont pas versionnés (fichiers générés, voir `.gitignore`).

**En attente :** relecture/validation des tomes 5 à 14 et du hors-série. Correction connue : tome 10, chapitre 6, l'explication de `@Bean(destroyMethod = "")` est à revoir (voir `README.md`, section tome 10).

## Prochain tome retenu : Sécurité

**Sujet :** protéger l'API de la bibliothèque (tomes 10 et 11) avec Spring Security.

- Spring Boot 4.2, Java 17, Spring Security 7.
- Authentification OAuth2/OIDC avec un fournisseur Keycloak dans Docker ; l'API devient *resource server* et valide des JWT.
- Rôles et droits : bibliothécaire (gestion des livres, prêts), adhérent (ses emprunts, ses réservations) ; `@PreAuthorize`, filtrage des données par propriétaire.
- Règles métier dans le service, jamais seulement dans le contrôleur.
- OWASP Top 10 appliqué à l'exemple : contrôle d'accès, injection (JPA paramétré), mauvaise configuration, secrets hors du dépôt, journalisation.
- Tests : `spring-security-test` (JWT simulé) et un test complet avec Keycloak (Testcontainers), en plus des tests métier.
- Chapitres proposés : 0 atelier ; 1 authentification vs autorisation, chaîne de filtres ; 2 ressource protégée par JWT ; 3 rôles et sécurité des méthodes ; 4 Keycloak et OIDC ; 5 droits sur les données (ownership) ; 6 OWASP et injection ; 7 secrets et configuration ; 8 tester la sécurité ; 9 synthèse (API complète protégée).

**Alternatives si la priorité change :** front Angular (titre « full stack »), observabilité (Micrometer, OpenTelemetry, Grafana), cloud AWS (le plus coûteux à exécuter).

## Méthode de travail (ne pas s'en écarter)

- **Un tome à la fois**, avec un compte rendu **« vérifié / non vérifié »**, puis validation avant le suivant.
- **Tout résultat imprimé est une sortie réelle** : les tests et les commandes ont été exécutés, `sorties/` les contient. On ne recopie jamais un résultat à la main.
- Exemples toujours sur le **fil rouge « bibliothèque »** ; **Java 17** ; texte en **français**.
- Texte : marqueurs remplacés par `sources-<tome>/assemble.py` ; préférer `@@frag` à `@@file` ; environ 5 pages par chapitre, 40 à 60 pages au total.
- Les ouvrages de `Assets/` servent de plan et de référence : **ne jamais recopier** textes, exemples ni jeux de données ; les citer en annexe C.
- **Aucun secret** dans le dépôt (clé d'API, mot de passe, état Terraform) ; les ignorer (`.gitignore`).
- Commit : `Tome N <sujet> : <ce qui a été exécuté>, texte et PDF ; README et sommaire`, puis `git push origin main`.

## Installer le poste

Prérequis :

- JDK 17 et Maven 3.9 ;
- Python 3.12 : `pip install markdown pygments pypdf pypdfium2 pillow numpy` ;
- Microsoft Edge pour le PDF : la constante `EDGE` de `livres/build.py` est un chemin Windows, à adapter sur un autre système ;
- Docker ;
- Git Bash sous Windows ;
- PlantUML seulement pour le tome UML (chemin du jar dans `livres/sources-uml/assemble.py`) ;
- Claude Code seulement pour le hors-série (abonnement ou `ANTHROPIC_API_KEY`).

Base Oracle des tomes 4, 5 et 13 (port **1522**) :

```
docker run -d --name biblio-oracle -p 1522:1521 -e ORACLE_PASSWORD=biblio_system gvenzl/oracle-xe:21-slim-faststart
docker logs -f biblio-oracle        # attendre « DATABASE IS READY TO USE! »
```

Récupérer le dépôt :

```
git clone https://github.com/simonet85/complete-java-books-training.git
cd complete-java-books-training
```

## Reconstruire un livre

Depuis `livres/`, pour un tome déjà écrit :

```
# exécuter les tests/commandes du tome (écrit sorties/), puis assembler et construire le PDF
(cd code/bibliotheque-<tome> && python executer.py)      # ou mvn test selon le tome
python sources-<tome>/assemble.py sources-<tome>/<tome>.src.md <tome>.md
python build.py <tome>.md <Titre>.pdf
```

Les commandes exactes de chaque tome sont dans `README.md` (section « Reconstruire »).

## Repères du dépôt

```
livres/
  build.py, book.css       markdown -> HTML -> PDF
  sources-<tome>/          gabarit <tome>.src.md + assemble.py (insère le code et les sorties réelles)
  code/bibliotheque-<tome>/ projet + chapitres/ + sorties/ + executer.py
  <tome>.md                source assemblée (générée, à ne pas éditer)
  <Titre>.pdf              livre final
Assets/                    livres de référence, jamais publiés
```

## Pièges d'environnement déjà rencontrés (Windows)

- Encodage : fichiers lus en Windows-1252 sous Java 17 (`application.properties`, `defaultSystem(Resource)`), `curl` qui envoie les accents en Windows-1252 (`--data-binary @fichier`), `javac -encoding UTF-8`.
- Git Bash : `MSYS_NO_PATHCONV=1` pour Docker ; `env -u MSYS_NO_PATHCONV ./mvnw` pour Maven Wrapper.
- Fins de ligne : `.gitattributes` (`*.sh text eol=lf`) ; Git avertit sur CRLF, c'est normal.
- Services et signaux : JVM terminée en 143 après TERM (`SuccessExitStatus=143`), `LANG` absent d'un service systemd.
- Chaque tome documente ses propres pièges dans `README.md` ; ils sont conservés dans les livres.

## Reprise pas à pas

1. `git pull` et lire `README.md`.
2. Vérifier l'état : `git status` doit être propre, `main` à jour avec `origin/main`.
3. Choisir le tome (sécurité par défaut) et l'écrire **en entier** : code, tests exécutés, sorties réelles, texte, PDF.
4. Mettre à jour `README.md` et `index.html`.
5. Compte rendu **vérifié / non vérifié**, puis commit et `git push origin main`.
6. Attendre la validation avant de commencer le tome suivant.
