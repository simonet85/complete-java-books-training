% Cloud avec LocalStack : S3, SQS, Lambda, DynamoDB et IAM sans compte AWS
<style>
/* propre au tome Cloud avec LocalStack : étiquette « Résultat » et sorties longues */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.0pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.0pt; line-height: 1.22; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
table { break-inside: avoid; }
figure.schema { margin: 2mm 0 4mm; }
.toc .tp-part { margin-top: 2mm; }
.toc p { margin: 0 0 .6mm; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Cloud avec<br>LocalStack</div>
  <div class="s">S3, SQS, Lambda, DynamoDB et IAM simulés ;<br>aucun compte AWS</div>
  <div class="rule"></div>
  <div class="m">Java 17 · AWS SDK for Java 2 · LocalStack 4.9.2<br>Docker Compose, files d'attente, fonctions, politiques</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt-septième de la série. Il reprend le fil rouge de la bibliothèque — un catalogue, des livres, des emprunts — et le fait tourner sur les services managés d'Amazon Web Services : stockage d'objets, files de messages, fonctions, base clé-valeur, identités. La différence avec un tutoriel cloud habituel tient en une phrase : **aucun compte AWS n'est nécessaire**. LocalStack simule les services sur le poste, dans un conteneur, avec les mêmes API.

L'intérêt n'est pas de collectionner des captures d'écran. C'est de comprendre ce que chaque service apporte, ce qu'il coûte en complexité, et où se cachent les erreurs qui ne pardonnent pas en production : une écriture non idempotente, une file sans lettre morte, une politique trop large, une URL signée qui expire au mauvais moment.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box clair" markdown="1">
Des résultats exécutés, pas des captures d'écran

Toutes les sorties marquées **Résultat** viennent de `code/bibliotheque-cloud` et ont été produites par `executer.py` sur la machine de l'auteur : conteneur remis à zéro, jar construit avec ses tests, 29 scripts exécutés dans l'ordre. Les identifiants de version, les horodatages et les tailles de code changent d'une campagne à l'autre ; les décisions, les statuts et les compteurs sont reproductibles.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven, Git Bash sous Windows, Python 3, Docker avec Compose et curl. Le premier lancement télécharge l'image `localstack/localstack:4.9.2` (environ 1 Go), les dépendances Maven et l'image d'exécution Java des fonctions. Comptez 4 Go de mémoire libre et un peu de patience : la première campagne est plus lente que les suivantes.
</div>

<h2 style="page-break-before: always">Sommaire</h2>

<div class="toc">
<p class="tp-part">Le banc</p>
<p><span class="n">1</span>Le banc LocalStack : un cloud sur le poste</p>
<p><span class="n">2</span>S3 : objets, versions et URL signées</p>
<p><span class="n">3</span>DynamoDB : clés, index et lectures</p>
<p class="tp-part">Écrire sans se tromper</p>
<p><span class="n">4</span>Conditions, verrou optimiste et transactions</p>
<p><span class="n">5</span>SQS : découpler par des files</p>
<p><span class="n">6</span>Lettres mortes et rejeu</p>
<p class="tp-part">Exécuter et protéger</p>
<p><span class="n">7</span>Lambda : une fonction dans la chaîne</p>
<p><span class="n">8</span>IAM : deux identités, deux besoins</p>
<p><span class="n">9</span>La chaîne complète, idempotente</p>
<p><span class="n">10</span>Bilan et porte de vérification</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire</p>
<p><span class="n">C</span>Sources</p>
</div>

# Le banc LocalStack : un cloud sur le poste {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce que LocalStack simule et ce qu'il ne simule pas ;
- lancer le banc et vérifier l'identité, la région et les services ;
- créer le bucket, les tables, les files et les 60 livres du catalogue ;
- lire un objet dans S3 et la même fiche dans DynamoDB.
</div>

## Pourquoi simuler le cloud

Un compte AWS réel coûte de l'argent, demande une carte bancaire, crée des ressources qui continuent de vivre après la fermeture du portable et expose des identifiants. Pour apprendre, ces trois inconvénients sont rédhibitoires. LocalStack les supprime : un conteneur écoute sur `http://127.0.0.1:4566`, accepte des identifiants factices, répond aux appels du SDK AWS et oublie tout quand on supprime le volume.

Le compromis est clair. LocalStack imite les **API**, pas l'infrastructure d'Amazon. Les temps de réponse, la facturation, la réplication inter-régions, la durabilité réelle et certaines validations de sécurité ne sont pas celles du cloud. Un exercice réussi ici prouve que le code appelle les bons services avec les bons paramètres ; il ne prouve pas que la facture sera maîtrisée ni que la latence sera acceptable à Tokyo.

@@fig banc|Un seul endpoint, sept services : le client Java ne sait pas qu'il parle à un simulateur.@@

Le banc utilise l'image `localstack/localstack:4.9.2`, le compte `000000000000`, la région `eu-west-3` et les identifiants `test` / `test`. Ces valeurs sont celles de la documentation LocalStack ; elles n'ont aucune valeur secrète. Le fichier `compose.yaml` déclare les services utiles :

```yaml
SERVICES: s3,sqs,dynamodb,lambda,iam,sts,logs
AWS_DEFAULT_REGION: eu-west-3
PERSISTENCE: "0"
S3_SKIP_SIGNATURE_VALIDATION: "0"
```

La dernière ligne mérite une explication. Par défaut, LocalStack ne vérifie pas la signature des URL S3 présignées : une URL expirée ou falsifiée répond quand même `200`. En mettant l'option à `0`, le simulateur valide la signature et l'expiration comme le fait S3. C'est indispensable pour que le chapitre 2 montre un vrai `403`, et c'est un bon réflexe : **un simulateur trop permissif donne une fausse confiance**.

<div class="box clair" markdown="1">
En clair

Un endpoint est une adresse unique. Le SDK AWS sait parler à Amazon ; on lui donne simplement une autre adresse. Toute la configuration tient dans `endpointOverride`, `region` et un fournisseur d'identifiants. Le reste du code — les requêtes, les objets, les erreurs — ne change pas.
</div>

## Le client Java

La classe `Config` centralise l'adresse et fabrique un client par service. Les clients sont légers à créer et doivent être fermés ; les classes de l'atelier les ouvrent dans un `try-with-resources`.

@@frag java fr/exemple/bibliotheque/cloud/Config.java|public static S3Client s3()|public static S3Presigner presigner()@@

Pour S3, `forcePathStyle(true)` est nécessaire : LocalStack sert les buckets en chemin (`/bibliotheque-cloud/...`) et non en sous-domaine (`bibliotheque-cloud.localhost...`). Sans cette option, le SDK construit une adresse que le simulateur ne résout pas.

Le catalogue est déterministe. Un livre porte un ISBN de treize chiffres, un titre, un auteur, un genre et une année. L'indice 42 reçoit le titre « La mer au bout de la nuit », qui sert de repère dans tous les chapitres.

@@frag java fr/exemple/bibliotheque/cloud/Generateur.java|public static List<Livre> livres|public static Emprunt emprunt@@

Soixante livres suffisent pour les démonstrations : les compteurs restent lisibles, les sorties tiennent dans une page, et les erreurs de conception apparaissent quand même. Le générateur produit toujours les mêmes clés, ce qui rend les sorties du livre reproductibles.

## Démarrer et vérifier

La campagne commence par `docker compose down -v` puis `docker compose up -d --wait`. Le `-v` supprime le volume : chaque campagne part d'un LocalStack vide. Le `--wait` attend le healthcheck ; le lanceur vérifie ensuite que les sept services répondent `available`.

@@cmd ch01/01-versions@@

Trois preuves apparaissent. Le healthcheck donne l'état des services ; `sts get-caller-identity` montre le compte et l'ARN ; le client Java liste des ressources vides. Le compte `000000000000` est le compte par défaut de LocalStack. L'identité `root` ne signifie pas que l'on est administrateur du poste : c'est le nom du principal simulé.

<div class="box piege" markdown="1">
Piège — croire que l'état survit

Avec `PERSISTENCE: "0"`, arrêter puis recréer le conteneur efface bucket, tables, files et fonctions. Un `docker compose restart` conserve l'état du conteneur ; un `down` suivi d'un `up` sans volume le perd. Ne mélangez pas les deux si vous voulez reprendre une démonstration.
</div>

## Créer le banc complet

La commande `atelier preparer` crée le bucket versionné, les deux tables, les sept files, le rôle Lambda et les 60 livres. Elle est idempotente : relancée, elle ne recrée pas ce qui existe et réécrit les livres.

@@cmd ch01/02-preparer@@

Le bucket est versionné (`Status: Enabled`). La table `bibliotheque_livres` est en `PAY_PER_REQUEST`, avec une clé partition `genre`, une clé de tri `isbn` et un index `par_annee`. Les sept files couvrent les besoins du livre : `emprunts-file` et sa lettre morte, `demonstration-file` pour les expériences, `retours.fifo` pour l'ordre, `pannes-file` et sa lettre morte, `depots-file` pour les dépôts.

Le mode de facturation `PAY_PER_REQUEST` évite de dimensionner la capacité à l'avance. C'est le choix raisonnable pour un catalogue de démonstration ; en production, une charge stable peut justifier le mode provisionné, moins cher à débit constant.

## Un livre, trois vues

Le même enregistrement est visible de trois façons : comme objet JSON dans S3, comme ensemble de métadonnées S3, et comme item DynamoDB. La commande `atelier objets` dépose le livre 42, le relit et liste les trois premières clés.

@@cmd ch01/03-premier-objet@@

L'ETag change à chaque contenu ; le `VersionId` identifie cette écriture précise. Les métadonnées sont des chaînes : `annee=2018`, pas un nombre. Dans DynamoDB, l'année est au contraire un nombre (`N`), ce qui permet de l'utiliser comme clé d'index et de la comparer. Un même champ peut donc avoir deux types selon le service ; c'est au code de faire la conversion.

La fiche DynamoDB ne contient pas de champ `version` : il est ajouté à l'écriture (`itemLivre`) mais la lecture le masque. Ce n'est pas un oubli : le modèle `Livre` décrit le catalogue, pas les métadonnées de concurrence. Le chapitre 4 utilisera ce champ directement.

## TP guidé

1. Lancez `docker compose up -d --wait`, puis `atelier sante` avant toute création. Relevez l'endpoint, le compte et la liste vide.
2. Exécutez `atelier preparer`, puis `atelier sante` de nouveau. Comptez les buckets, tables, files, fonctions et rôles.
3. Déposez le livre 42 avec `atelier objets`. Recommencez : le contenu est identique, mais le `VersionId` change. Pourquoi ?
4. Modifiez le générateur pour que l'indice 7 reçoive le genre `Polar`, reconstruisez et préparez. Vérifiez avec `atelier fiche Polar 9780000000007`.
5. Arrêtez le conteneur avec `docker compose stop`, redémarrez-le avec `docker compose start` et vérifiez que le bucket existe encore. Puis faites `down -v` et `up` : que reste-t-il ?

## Exercices

1. Pourquoi `forcePathStyle(true)` est-il nécessaire avec LocalStack ?
2. Le compte `000000000000` est-il un secret ? Justifiez.
3. Que se passe-t-il si l'on oublie `--wait` au démarrage ?
4. Pourquoi le générateur est-il déterministe ? Donnez deux avantages pour ce livre.
5. Le mode `PAY_PER_REQUEST` dispense-t-il de surveiller les coûts ? Pourquoi ?

## À retenir

- LocalStack simule les API AWS sur un endpoint local ; ce n'est pas AWS.
- Le SDK se configure avec un endpoint, une région et des identifiants.
- `forcePathStyle` est requis pour S3 dans LocalStack.
- `S3_SKIP_SIGNATURE_VALIDATION=0` rend les URL présignées réellement vérifiées.
- Sans persistance, `down -v` remet le banc à zéro.
- Le catalogue est déterministe : mêmes clés, mêmes titres, sorties reproductibles.

# S3 : objets, versions et URL signées {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer un objet, sa clé et son préfixe ;
- lire les métadonnées et énumérer un préfixe ;
- comprendre le versionnement et l'historique d'un objet ;
- produire une URL présignée, la consommer, puis constater son expiration.
</div>

## Un bucket n'est pas un disque

S3 stocke des **objets** dans des **buckets**. Un objet a une clé, un contenu, un type, des métadonnées et éventuellement une version. Il n'y a pas de dossiers : `livres/9780000000042.json` est une clé dont le préfixe est `livres/`. Les consoles affichent des dossiers, mais l'API ne connaît que des chaînes. Cette nuance explique pourquoi un préfixe est rapide à lister et pourquoi renommer un « dossier » revient à recopier chaque objet.

@@fig s3|Le bucket, le versionnement et l'URL présignée : trois façons d'accéder au même objet.@@

Le catalogue utilise trois préfixes : `livres/` pour les fiches, `retours/` pour les retours d'emprunt, `exports/` pour les publications. Le préfixe n'est pas une sécurité : il organise les listages et les notifications. La sécurité vient des politiques IAM, vues au chapitre 8.

## Écrire avec des métadonnées

L'écriture pose le contenu JSON et trois métadonnées. Les métadonnées S3 sont limitées, stockées avec l'objet et lues sans télécharger le contenu.

@@frag java fr/exemple/bibliotheque/cloud/Stockage.java|public PutObjectResponse deposer(Livre|public PutObjectResponse deposer(String@@

Les clés de métadonnées sont normalisées en minuscules par HTTP. `genre` devient `genre`, mais la valeur `Fantasy` est écrite en minuscules par le code (`fantasy`) pour éviter les surprises. Le type `application/json` est déclaré : il ne change pas le contenu, mais il aide les clients et les navigateurs.

## Métadonnées et listage

`head-object` renvoie l'en-tête de l'objet sans son corps ; `list-objects-v2` énumère les clés d'un préfixe. Les deux appels sont indépendants du contenu.

@@cmd ch02/01-metadonnees@@

La taille annoncée est 115 octets pour l'objet 42, alors que la première écriture du chapitre 1 en faisait 127. L'écart vient du contenu : la version courante porte le titre « La mer au bout de la nuit (edition 3) », plus long, mais l'ordre des champs et les espaces de sérialisation changent aussi. Ne déduisez jamais un contenu d'une taille ; lisez l'objet.

Le champ `ServerSideEncryption: AES256` apparaît : LocalStack chiffre par défaut, comme S3 le fait pour les nouveaux buckets. Ce n'est pas une preuve de sécurité forte — la clé est gérée par le service —, mais cela rappelle que le chiffrement au repos est devenu le comportement par défaut.

<div class="box piege" markdown="1">
Piège — confondre préfixe et dossier

`livres/` n'existe pas comme objet. Si vous supprimez tous les objets `livres/...`, le préfixe disparaît de la console. Un `list-objects-v2` avec `prefix=livres/` ne renvoie que les clés qui commencent par cette chaîne, pas un dossier vide.
</div>

## Versionner

Le versionnement conserve chaque écriture sous un `VersionId`. Il protège contre l'écrasement accidentel et permet de lire une ancienne édition. Il a un coût : chaque version est stockée et facturée.

@@frag java fr/exemple/bibliotheque/cloud/Stockage.java|public ListObjectVersionsResponse versions|public PresignedGetObjectRequest presigner@@

La commande `atelier versions` dépose trois éditions du livre 42, puis liste l'historique.

@@cmd ch02/02-versions@@

Cinq versions apparaissent, pas trois. Il y a l'écriture initiale de `preparer`, celle de `atelier objets` au chapitre 1, puis les trois éditions de cette commande. C'est exactement ce que le versionnement doit montrer : **l'historique n'est pas l'historique des commandes, c'est celui des écritures**. Un lecteur qui rejoue la campagne obtient le même nombre de versions ; un lecteur qui a fait des essais entre-temps peut en avoir davantage.

La version courante est identifiée par `IsLatest: true`. Les autres restent lisibles si on connaît leur `VersionId`. Supprimer un objet versionné ne supprime pas les versions : cela ajoute un **marqueur de suppression**, et l'objet disparaît des listages ordinaires. Pour effacer vraiment, il faut supprimer chaque version.

## URL présignée

Une URL présignée donne un droit temporaire de lecture (ou d'écriture) à quelqu'un qui n'a pas d'identité AWS. La signature couvre la méthode, la clé, l'expiration et les en-têtes signés. Elle est calculée avec la clé secrète ; le porteur de l'URL n'a pas besoin de cette clé.

@@frag java fr/exemple/bibliotheque/cloud/Stockage.java|public PresignedGetObjectRequest presigner|public void configurerNotifications@@

La commande produit une URL de 60 secondes et une URL de 5 secondes. La longue est consommée immédiatement ; la courte est consommée une première fois, puis une seconde fois après sept secondes.

@@cmd ch02/03-presigner@@

La première lecture renvoie `200` et le JSON du livre. La courte URL renvoie `200` tant qu'elle est valide, puis `403` après expiration. Le message d'erreur de S3 distingue `Request has expired` d'une signature invalide ; ici seul le code est affiché. En production, une URL présignée ne doit jamais être journalisée en clair : elle est un secret temporaire.

<div class="box piege" markdown="1">
Piège — l'URL présignée qui fuit

Une URL présignée est un porteur : quiconque l'a peut lire l'objet jusqu'à expiration. Ne la mettez pas dans un journal, un ticket ou un message public. Préférez une durée courte, une clé précise et, si possible, une restriction d'adresse IP ou de méthode. LocalStack ne teste pas ces restrictions ; AWS le fait.
</div>

## TP guidé

1. Déposez un objet `exports/test.json` avec `atelier objets` modifié ou un petit programme Java. Listez `exports/` et vérifiez la taille.
2. Générez une URL de 10 secondes, consommez-la immédiatement, attendez 12 secondes et recommencez. Relevez les codes.
3. Changez `S3_SKIP_SIGNATURE_VALIDATION` en `"1"`, recréez le banc et rejouez l'URL expirée. Que se passe-t-il ? Expliquez le danger.
4. Listez les versions du livre 42, puis supprimez l'objet sans supprimer les versions. L'objet apparaît-il encore dans `list-objects-v2` ? Dans `list-object-versions` ?
5. Pourquoi le versionnement ne remplace-t-il pas une sauvegarde ?

## Exercices

1. Une clé S3 peut-elle contenir des espaces ? Des caractères Unicode ? Pourquoi faut-il les encoder dans une URL ?
2. `head-object` télécharge-t-il le contenu ? Que renvoie-t-il exactement ?
3. Pourquoi la taille de l'objet 42 n'est-elle pas la même au chapitre 1 et au chapitre 2 ?
4. Une URL présignée de 60 secondes est-elle chiffrée ? Signée ? Les deux ?
5. Que se passe-t-il si l'on supprime un objet versionné sans préciser de version ?

## À retenir

- S3 ne connaît que des clés ; les préfixes sont des conventions.
- Les métadonnées sont des chaînes, lues sans télécharger le corps.
- Le versionnement conserve chaque écriture et facture chaque version.
- Une URL présignée est un droit temporaire, pas un chiffrement.
- Sans validation de signature, LocalStack accepte l'expiré : vérifiez toujours avec l'option `S3_SKIP_SIGNATURE_VALIDATION=0`.

# DynamoDB : clés, index et lectures {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- choisir une clé de partition et une clé de tri qui servent les requêtes ;
- distinguer `GetItem`, `Query` et `Scan` ;
- ajouter un index secondaire global pour interroger par année ;
- lire les compteurs et comprendre le coût d'un scan.
</div>

## Une table, une clé

DynamoDB est une base clé-valeur documentaire. Une table n'a pas de schéma imposé, mais elle a une **clé primaire** obligatoire. Cette clé peut être simple (une partition) ou composite (partition + tri). Toutes les autres colonnes sont libres.

Le catalogue choisit `genre` en partition et `isbn` en tri. Ce n'est pas un choix esthétique : il découle des requêtes. On lit un livre par son genre et son ISBN ; on liste les livres d'un genre ; on ne cherche presque jamais un livre par son seul ISBN sans connaître son genre. La partition `genre` place les livres d'un même genre sur la même partition, ce qui rend la lecture d'un genre peu coûteuse. La contrepartie est le **hot partition** : si un genre représente 80 % des livres et des lectures, il concentre la charge.

<div class="box clair" markdown="1">
En clair

En DynamoDB, la clé primaire n'est pas un index parmi d'autres : c'est l'identité de l'item. Sans la clé complète, `GetItem` ne peut pas répondre. Pour toute autre question, il faut un index ou un scan. C'est pour cela que la modélisation commence par les requêtes, pas par les entités.
</div>

@@fig dynamo|Clé composite, index par année et conditions d'écriture : la table du catalogue.@@

La table des emprunts utilise une clé simple `empruntId`. Un emprunt se lit par son identifiant ; l'ISBN et l'adhérent sont des attributs. Cette table active un TTL sur `expireLe`, vu au chapitre 4.

## Créer les tables

La création est idempotente : `describeTable` d'abord, `createTable` seulement si la table manque, puis attente de l'état `ACTIVE`. L'index `par_annee` projette tous les attributs (`ALL`), ce qui évite une seconde lecture pour afficher le titre.

@@frag java fr/exemple/bibliotheque/cloud/DynamoBiblio.java|public void creerTables|private void creerTable@@

Le chargement utilise `BatchWriteItem` par paquets de 25, la limite d'écritures d'un lot. Il ne vérifie pas les échecs partiels (`UnprocessedItems`) : sur 60 livres, le risque est nul ; sur un million, il faudrait boucler. C'est un exemple de code volontairement simple mais qu'il ne faut pas copier tel quel à grande échelle.

## Lire par la clé

`atelier fiche Fantasy 9780000000042` fait un `GetItem` avec la clé complète. C'est l'opération la plus rapide et la moins chère : une unité de lecture pour un item de moins de 4 Ko en lecture éventuellement cohérente.

@@cmd ch03/01-cles@@

La requête par genre utilise `Query` avec une condition sur la clé de partition. Elle ne peut pas filtrer sur le titre sans un filtre post-lecture, qui ne réduit pas le coût. Ici, cinq résultats sont demandés (`limit(5)`) : le livre 42, dixième Fantasy, n'apparaît pas. Ce n'est pas une erreur, c'est une pagination implicite.

Le schéma affiché par l'API rappelle que `annee` est un nombre et que `genre` et `isbn` sont des chaînes. Le type compte : une clé `N` ne se compare pas à une chaîne, et une valeur `"2018"` ne trouve pas `2018`.

## Lire par l'index

L'index `par_annee` a pour clé de partition `annee` et pour clé de tri `isbn`. Il permet de répondre à « tous les livres de 2018 » sans scanner la table.

@@cmd ch03/02-index@@

La lecture d'index est **éventuellement cohérente** : elle peut renvoyer un état légèrement antérieur à l'écriture. Pour un catalogue mis à jour rarement, c'est acceptable. Pour vérifier une écriture immédiatement, il faut lire la table de base avec `consistentRead(true)`.

L'index projette `ALL`, donc le titre et l'auteur sont disponibles sans relire la table. Une projection `KEYS_ONLY` serait moins coûteuse en stockage mais demanderait une lecture supplémentaire pour chaque résultat. Le choix dépend du rapport entre lectures et écritures.

## Le chargement et ses compteurs

`atelier etat` donne une vue synthétique : objets S3, items DynamoDB, files et fonction. Au chapitre 3, la fonction n'existe pas encore.

@@cmd ch03/03-chargement@@

Soixante livres dans S3 et soixante dans DynamoDB : les deux copies sont alignées. Les files sont vides, ce qui est l'état attendu avant les chapitres de messagerie. La fonction est absente : `etat` l'indique sans échouer, ce qui est une bonne habitude pour un tableau de bord.

Les deux fiches choisies montrent que le genre fait partie de la clé : `Poesie 9780000000003` et `Histoire 9780000000006` existent, alors que `Polar 9780000000007` n'existe pas. Un ISBN seul ne suffit pas ; il faut le genre. C'est une contrainte de modélisation, pas un bug.

## GetItem, Query, Scan

| Opération | Clé | Coût | Usage |
|---|---|---|---|
| `GetItem` | complète | 1 lecture (environ) | fiche par identité |
| `Query` | partition + tri | proportionnel aux items lus | liste d'un genre, d'une année |
| `Scan` | aucune | toute la table | export, contrôle, jamais en ligne |

Un `Scan` lit chaque item et facture chaque lecture, même si un filtre rejette 99 % des résultats. Le compteur `compter` de l'atelier utilise un `Scan` avec `Select.COUNT` : c'est acceptable pour 60 items, pas pour un catalogue réel. En production, on maintient un compteur agrégé ou on interroge CloudWatch.

<div class="box piege" markdown="1">
Piège — l'index qui ne sert à rien

Un index n'est utile que si la requête utilise sa clé de partition en égalité. `par_annee` répond à « année = 2018 ». Il ne répond pas efficacement à « année > 2000 » ni à « titre contient mer ». Pour ces questions, il faut un autre index, un moteur de recherche, ou accepter un scan. Ne créez pas un index « au cas où » : chaque index coûte en écriture et en stockage.
</div>

## TP guidé

1. Ajoutez un livre avec `atelier doublon` ? Non : utilisez un petit programme ou la console pour écrire `Polar 9780000000101`. Vérifiez `fiche`, puis `genre Polar`.
2. Interrogez `par_annee` pour 1954 et 2020. Combien de livres chaque année contient-elle ?
3. Modifiez la projection de l'index en `KEYS_ONLY`, recréez les tables et observez ce que `annee 2018` peut encore afficher.
4. Chronométrez `atelier fiche` et `atelier etat` sur 60 livres, puis imaginez le rapport sur 1 million.
5. Pourquoi `GetItem` ne peut-il pas lire un livre si l'on ne connaît que l'ISBN ?

## Exercices

1. Pourquoi la clé de partition est-elle `genre` et non `isbn` ?
2. Qu'est-ce qu'une hot partition ? Donnez un exemple avec le catalogue.
3. `Query` sur `genre` sans condition de tri parcourt-il tout le genre ? Comment limiter ?
4. Pourquoi une lecture d'index est-elle éventuellement cohérente ?
5. Quand un `Scan` est-il légitime ?

## À retenir

- La clé primaire est l'identité de l'item ; elle découle des requêtes.
- Une clé composite permet `GetItem` et `Query`, pas une recherche arbitraire.
- Un index secondaire global répond à une autre question, avec un coût d'écriture.
- `Scan` lit tout et facture tout : à éviter en ligne.
- Les types des attributs de clé comptent (`S` contre `N`).

# Conditions, verrou optimiste et transactions {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire sans écraser une fiche existante ;
- protéger une mise à jour par un numéro de version ;
- écrire deux items en tout ou rien ;
- comprendre le TTL et ses limites.
</div>

## Le problème du dernier qui écrit

Deux personnes lisent la même fiche, la modifient, puis enregistrent. Sans précaution, la seconde écrase la première : c'est le **lost update**. Une base relationnelle le règle avec des transactions et des verrous ; DynamoDB le règle avec des conditions et des transactions explicites. Le principe est le même : l'écriture ne s'applique que si l'état attendu est encore vrai.

## Écrire seulement si absent

La première protection est la condition `attribute_not_exists(isbn)`. Elle transforme un `PutItem` en « insérer si nouveau ». Si l'item existe, DynamoDB renvoie `ConditionalCheckFailedException` et n'écrit rien.

@@frag java fr/exemple/bibliotheque/cloud/DynamoBiblio.java|public String doublon|public void supprimer@@

La commande crée un livre de test, tente une seconde écriture, puis supprime la fiche pour laisser le catalogue à 60 livres.

@@cmd ch04/01-doublon@@

La première écriture réussit, la seconde est refusée et renvoie le titre existant. Le ménage est explicite : sans lui, le compteur de la table passerait à 61 et la porte de fin échouerait. Dans un vrai service, on ne supprime pas la fiche : on renvoie une erreur métier `409 Conflict` au client.

La condition porte sur `isbn`, pas sur la clé complète. En DynamoDB, une condition sur un attribut non clé est évaluée après avoir trouvé l'item par sa clé ; ici l'item est identifié par `(genre, isbn)`, et `isbn` est aussi un attribut. La condition fonctionne, mais le message d'erreur ne dit pas quel attribut a échoué. Pour un diagnostic précis, utilisez `ReturnValuesOnConditionCheckFailure`.

## Verrou optimiste

Le verrou optimiste ajoute un numéro `version`. On lit l'item et sa version, on calcule la nouvelle valeur, puis on écrit avec la condition `version = versionLue`. Si quelqu'un a modifié l'item entre-temps, la condition échoue ; l'appelant peut relire et recommencer.

@@frag java fr/exemple/bibliotheque/cloud/DynamoBiblio.java|public String versionner|private String modifierTitre@@

La commande effectue deux mises à jour avec la même version attendue : la première passe, la seconde échoue.

@@cmd ch04/02-version@@

Le premier appel passe de la version 1 à 2. Le second utilise encore la version 1 : il est refusé. La fiche montre le titre « (relu) », preuve que la première écriture a bien eu lieu. Le titre « (encore) » n'existe nulle part.

Le verrou optimiste ne bloque personne : il parie qu'il n'y aura pas de conflit et échoue proprement sinon. Il est adapté aux lectures nombreuses et aux conflits rares. Sous forte contention, il faut réessayer avec un backoff, ou passer à une écriture atomique conditionnelle qui ne dépend pas d'une lecture préalable.

<div class="box piege" markdown="1">
Piège — comparer la mauvaise version

Si vous lisez la version, puis effectuez une autre écriture avant l'update, la condition peut encore passer si cette écriture n'a pas changé `version`. Toute mise à jour doit incrémenter `version`, sinon le verrou ne protège que les écritures qui le respectent. La discipline doit être portée par un seul module, pas par chaque appelant.
</div>

## Transactions

`TransactWriteItems` regroupe jusqu'à 100 écritures dans plusieurs tables. Toutes réussissent ou aucune. L'atelier tente deux insertions : la première est valide, la seconde exige qu'un ISBN existe déjà — ce qui est faux. La transaction est annulée.

@@frag java fr/exemple/bibliotheque/cloud/DynamoBiblio.java|public String transaction|public void creerEmprunt@@

@@cmd ch04/03-transaction@@

Aucun des deux livres n'est présent : c'est la preuve de l'atomicité. Une transaction DynamoDB n'est pas un verrou long : elle dure le temps de la requête. Elle coûte deux fois plus qu'une écriture simple et ne remplace pas une saga pour des opérations longues ou externes.

Le TTL est activé sur `expireLe`. DynamoDB supprime les items expirés en arrière-plan, généralement dans les 48 heures. Un item expiré peut donc encore être lu après sa date : le TTL **nettoie**, il ne **filtre** pas. Si l'application doit ignorer les emprunts expirés, elle doit tester `expireLe` elle-même.

## TP guidé

1. Écrivez un livre `Essai 9780000000200`, puis tentez le même `PutItem` sans condition. Combien de versions l'item a-t-il ? Que signifie l'écrasement ?
2. Ajoutez une boucle de réessai au verrou optimiste : relisez et réessayez trois fois. Provoquez un conflit avec deux threads.
3. Modifiez la transaction pour que la seconde condition soit vraie. Vérifiez que les deux items apparaissent.
4. Créez un emprunt avec `expireLe` dans le passé, attendez, et lisez-le. Est-il encore là ? Pourquoi ?
5. Pourquoi une transaction ne peut-elle pas inclure un appel HTTP externe ?

## Exercices

1. Quelle est la différence entre une condition et une transaction ?
2. Pourquoi le verrou optimiste est-il adapté aux conflits rares ?
3. Que se passe-t-il si l'on oublie d'incrémenter `version` ?
4. Le TTL supprime-t-il l'item immédiatement à l'expiration ?
5. Une transaction de 100 écritures peut-elle traverser deux régions ?

## À retenir

- `attribute_not_exists` insère sans écraser.
- Le verrou optimiste compare une version lue et échoue proprement.
- `TransactWriteItems` est tout ou rien, dans la limite de 100 écritures.
- Le TTL nettoie en arrière-plan ; il ne filtre pas les lectures.
- Chaque condition doit être portée par un module unique.

# SQS : découpler par des files {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi une file sépare le producteur du consommateur ;
- envoyer, recevoir et supprimer un message ;
- lire une fenêtre de visibilité et éviter le double traitement ;
- utiliser une file FIFO et sa déduplication.
</div>

## Pourquoi une file

Un retour d'emprunt peut être traité immédiatement : l'application reçoit le retour, met à jour la base, répond. Mais si la mise à jour échoue, il faut réessayer ; si le service est lent, l'utilisateur attend ; si un pic arrive, tout s'écroule. Une file introduit un tampon : le producteur dépose un message et repart, le consommateur le traite à son rythme, et un échec peut être retenté sans perdre la demande.

@@fig files|Producteur, file, consommateur : la visibilité et la lettre morte rendent les pannes visibles.@@

SQS propose deux familles. Les files **standard** offrent un débit très élevé, une livraison **au moins une fois** et aucun ordre garanti. Les files **FIFO** garantissent l'ordre par groupe et une déduplication sur une fenêtre de cinq minutes, avec un débit plus limité. Le catalogue utilise une standard pour les retours et une FIFO pour montrer la déduplication.

## Créer les files

La création pose la fenêtre de visibilité et la politique de lettre morte. Une file principale sans lettre morte perd les messages empoisonnés après les tentatives ; une file avec lettre morte les conserve pour analyse.

@@frag java fr/exemple/bibliotheque/cloud/Files.java|public void creerFiles|private void creerFile@@

`emprunts-file` a une visibilité de 30 secondes et une lettre morte après deux réceptions. `demonstration-file` a une visibilité de 2 secondes pour l'expérience. `retours.fifo` désactive la déduplication basée sur le contenu : l'atelier fournit lui-même un identifiant. `pannes-file` a une visibilité d'une seconde pour accélérer la démonstration.

## Envoyer et recevoir

Un message est une chaîne. `SendMessage` renvoie un identifiant ; `ReceiveMessage` renvoie un ou plusieurs messages avec un **receipt handle**, un jeton temporaire qui prouve que vous avez le droit de supprimer ce message.

@@frag java fr/exemple/bibliotheque/cloud/Files.java|public String envoyer(String nom, String corps, Map|public List<Message> recevoir@@

La commande envoie un message dans `demonstration-file`, puis le relit et le supprime.

@@cmd ch05/01-envoi@@

Après l'envoi, `visibles=1`. Après la lecture et la suppression, `visibles=0`. Le corps contient le texte envoyé, mais le message SQS n'a pas de schéma : c'est au consommateur de parser le JSON, de valider les champs et de décider quoi faire d'un message malformé.

Supprimer un message ne le supprime pas de l'historique : SQS ne conserve pas d'historique. Une fois supprimé, il est parti. Si le consommateur échoue avant la suppression, le message redevient visible après la fenêtre et sera réessayé.

## Fenêtre de visibilité

Quand un consommateur reçoit un message, SQS le rend invisible pour les autres pendant la **visibility timeout**. S'il ne le supprime pas avant la fin, le message redevient visible. C'est ce qui permet les réessais, et c'est aussi ce qui provoque des doublons si le traitement est plus long que la fenêtre.

@@frag java fr/exemple/bibliotheque/cloud/Files.java|public String visibilite|public String fifo@@

@@cmd ch05/02-visibilite@@

La première lecture trouve un message. La deuxième, immédiate, en trouve zéro : le message est en vol. Après 2,5 secondes — la fenêtre est de 2 secondes —, il est de nouveau visible, puis supprimé. La sortie est condensée sur une ligne, mais elle contient les trois nombres.

En production, la fenêtre doit être supérieure à la durée p95 du traitement. Si elle est trop courte, le message est repris alors que le premier consommateur travaille encore : double effet. Si elle est trop longue, un consommateur mort bloque le message longtemps. On ajuste avec `ChangeMessageVisibility` pour prolonger un traitement long.

<div class="box piege" markdown="1">
Piège — traiter puis supprimer, sans idempotence

Le scénario classique : le consommateur met à jour la base, puis plante avant de supprimer le message. Le message revient et la mise à jour est rejouée. Si l'opération n'est pas idempotente, elle compte deux fois. La solution n'est pas d'augmenter la visibilité : c'est de rendre le traitement idempotent, comme au chapitre 9.
</div>

## FIFO et déduplication

Une file FIFO garantit l'ordre par `MessageGroupId` et déduplique les messages qui portent le même `MessageDeduplicationId` pendant cinq minutes. L'atelier envoie deux fois le même retour avec le même identifiant.

@@frag java fr/exemple/bibliotheque/cloud/Files.java|public String fifo|public String pannes@@

@@cmd ch05/03-fifo@@

Les deux envois renvoient le même identifiant de message : le second a été dédupliqué. Un seul message est reçu. Attention : la déduplication ne vaut que dans la fenêtre de cinq minutes et pour la même file. Ce n'est pas une garantie d'idempotence éternelle ; c'est une réduction des doublons.

Une file FIFO ne garantit pas l'ordre global, seulement l'ordre par groupe. Deux groupes différents peuvent être traités en parallèle. Le choix du groupe est donc un choix de concurrence : un groupe par adhérent, par exemple, sérialise les retours d'un même adhérent sans bloquer les autres.

## TP guidé

1. Envoyez trois messages dans `demonstration-file`, recevez-en deux avec `maxNumberOfMessages=2`, puis supprimez-les. Combien restent visibles ?
2. Modifiez la visibilité de `demonstration-file` à 10 secondes, envoyez un message, lisez-le, attendez 5 secondes et relisez. Que constatez-vous ?
3. Envoyez deux messages FIFO avec des `MessageGroupId` différents et le même `MessageDeduplicationId`. Sont-ils dédupliqués ?
4. Provoquez un échec de consommateur après la mise à jour mais avant la suppression. Combien de fois l'effet est-il appliqué ?
5. Pourquoi une file standard ne peut-elle pas garantir l'ordre ?

## Exercices

1. Quelle est la différence entre « au moins une fois » et « exactement une fois » ?
2. À quoi sert le receipt handle ?
3. Pourquoi la visibilité doit-elle être supérieure à la durée du traitement ?
4. Que se passe-t-il si un message n'est jamais supprimé et que la file n'a pas de lettre morte ?
5. Pourquoi la déduplication FIFO ne suffit-elle pas à rendre un traitement idempotent ?

## À retenir

- Une file découple le producteur du consommateur et absorbe les pics.
- SQS standard livre au moins une fois, sans ordre global.
- La visibilité rend un message invisible, puis le rend de nouveau visible.
- Le receipt handle autorise la suppression ; sans suppression, le message revient.
- FIFO ordonne par groupe et déduplique cinq minutes, pas pour toujours.

# Lettres mortes et rejeu {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- configurer une file de lettre morte et une politique de redrive ;
- distinguer un échec transitoire d'un message empoisonné ;
- constater le passage en lettre morte après deux tentatives ;
- rejouer un message après correction.
</div>

## Le message qui bloque tout

Un message malformé ou un traitement qui échoue toujours finit par bloquer la file : il est repris, échoue, revient, encore et encore. La **dead-letter queue** (DLQ) est une file où l'on déplace les messages qui ont dépassé un nombre de réceptions. Elle permet de continuer à traiter les autres et de garder le poison pour analyse.

La politique de redrive est portée par la file principale. Elle indique la cible et le nombre maximal de réceptions (`maxReceiveCount`). Ici, `emprunts-file` envoie vers `emprunts-dlq` après deux réceptions.

@@cmd ch06/01-redrive@@

La politique est un JSON dans un attribut : `deadLetterTargetArn` et `maxReceiveCount`. La visibilité de 30 secondes explique le délai entre deux tentatives. En production, on ajoute une alarme sur `ApproximateNumberOfMessagesVisible` de la DLQ : une DLQ qui se remplit est un symptôme, pas une solution.

## Épuiser les lectures

`pannes-file` a une visibilité d'une seconde et une lettre morte après deux réceptions. La commande envoie un message « poison E-779 » et tente trois lectures, en rendant le message visible après chaque réception.

@@cmd ch06/02-pannes@@

Deux lectures utiles, puis le message est déplacé vers `pannes-dlq`. La troisième boucle ne trouve plus rien dans la file principale. Le corps `poison E-779` est conservé dans la lettre morte : on peut l'inspecter, le corriger, puis le rejouer.

Le compteur `lectures utiles 2` correspond à `maxReceiveCount=2`. La première réception rend le message invisible ; le code le rend visible immédiatement pour accélérer. En conditions réelles, on attendrait la fin de la visibilité. La démonstration est plus rapide, mais le principe est le même.

<div class="box piege" markdown="1">
Piège — la DLQ sans rejeu

Une lettre morte n'est pas une poubelle. Si personne ne la surveille et ne la rejoue, les messages sont perdus pour le métier, même s'ils sont techniquement conservés. Il faut une procédure : alerter, diagnostiquer, corriger, rejouer, vérifier. Le chapitre suivant montre le rejeu manuel ; en production, on l'automatise avec précaution.
</div>

## Rejouer

Le rejeu consiste à lire la lettre morte, renvoyer le corps dans la file principale, puis supprimer le message de la lettre morte. L'ordre importe : renvoyer d'abord, supprimer ensuite. Si l'on supprime d'abord et que l'envoi échoue, le message est perdu.

@@frag java fr/exemple/bibliotheque/cloud/Files.java|public String rejouerPannes|public String etat@@

@@cmd ch06/03-rejeu@@

Un message est rejoué et consommé. Les deux files sont vides. Le rejeu ne corrige pas le poison : il le remet dans la file. Si le traitement échoue encore, il retournera en lettre morte. C'est pourquoi il faut corriger la cause avant de rejouer, ou router les messages corrigés vers une file de quarantaine.

Le rejeu manuel est volontairement simple : une boucle de lecture, un envoi, une suppression. En production, on ajoute un identifiant de rejeu, une trace, un plafond de tentatives et une alerte. On ne rejoue jamais en aveugle un million de messages.

## TP guidé

1. Modifiez `maxReceiveCount` à 3, recréez les files et refaites `atelier pannes`. Combien de lectures utiles ?
2. Envoyez un message valide dans `pannes-file` après le poison. Est-il bloqué derrière lui ? Pourquoi ?
3. Rejouez la lettre morte deux fois de suite. Que se passe-t-il si le message est toujours poison ?
4. Ajoutez une alarme CloudWatch sur la DLQ (ou simulez-la) et décrivez le seuil.
5. Pourquoi faut-il renvoyer avant de supprimer lors d'un rejeu ?

## Exercices

1. Quelle est la différence entre une erreur transitoire et un message empoisonné ?
2. Pourquoi une DLQ ne doit-elle pas être laissée sans surveillance ?
3. Que se passe-t-il si `maxReceiveCount` vaut 1 ?
4. Pourquoi le rejeu doit-il être idempotent ?
5. Une DLQ peut-elle avoir sa propre DLQ ? Pourquoi ?

## À retenir

- Une DLQ reçoit les messages qui dépassent `maxReceiveCount`.
- La politique de redrive vit sur la file principale.
- Un message empoisonné doit être diagnostiqué, pas seulement rejoué.
- Le rejeu renvoie puis supprime ; l'inverse peut perdre le message.
- Une DLQ qui se remplit est une alerte, pas un fonctionnement normal.

# Lambda : une fonction dans la chaîne {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- empaqueter une fonction Java et la déployer via S3 ;
- invoquer la fonction directement et lire ses journaux ;
- brancher une file SQS comme source d'événements ;
- comprendre le cold start et les limites d'exécution.
</div>

## Pourquoi une fonction

Une fonction Lambda exécute du code sans serveur à gérer. On lui donne un événement, elle rend un résultat, et elle est facturée au temps d'exécution. Dans la chaîne du livre, elle transforme un retour d'emprunt en mise à jour DynamoDB. Elle pourrait être un service Spring Boot, mais la fonction impose une discipline utile : pas d'état local, un démarrage rapide, des erreurs explicites.

@@fig lambda|Le zip, le stockage du code, la fonction et ses deux entrées : invocation directe et file SQS.@@

Le runtime est `java17`, la mémoire 1024 Mo, le délai 60 secondes. Le handler est `fr.exemple.bibliotheque.cloud.FonctionRetour::handleRequest`. La fonction reçoit un `SQSEvent` et renvoie une chaîne JSON.

## Empaqueter

Un zip Lambda Java doit contenir les classes et toutes leurs dépendances. Le projet produit un fat jar `fonction-retour.jar`, puis l'atelier le place dans le zip sous `lib/fonction-retour.jar`. Ce chemin n'est pas décoratif : le chargeur de classes de Lambda cherche les jars dans `lib/`, pas à la racine du zip. Un jar à la racine provoque un `ClassNotFoundException` au premier appel.

@@frag java fr/exemple/bibliotheque/cloud/Fonctions.java|public String deployer|public String invoquer@@

Le code est d'abord déposé dans S3 (`code/fonction-retour-<epoch>.zip`), puis Lambda lit ce zip. Cette indirection est celle d'AWS : `CreateFunction` accepte soit un zip inline (limité), soit un objet S3. Pour une mise à jour, on appelle `UpdateFunctionCode`, on attend l'état stable, puis on met à jour la configuration. Si l'on enchaîne les deux sans attendre, AWS renvoie `409 An update is in progress`.

## Déployer

@@cmd ch07/01-deploiement@@

La fonction est `Active`, en `java17`, avec 1024 Mo et un délai de 60 secondes. La taille du code (24 827 314 octets) est celle du zip, pas du jar seul. Le déploiement a pris quelques secondes : LocalStack démarre un conteneur d'exécution Java, ce qui est l'équivalent local d'un cold start.

<div class="box clair" markdown="1">
En clair

Un cold start est le temps de démarrage d'un environnement d'exécution avant le premier appel. En Java, la JVM et le chargement des classes pèsent. Une fonction Java peut donc être plus lente au premier appel qu'une fonction Node ou Python, mais elle reste chaude ensuite. Le log `Max Memory Used: 1024 MB` indique que la JVM a réservé toute la mémoire allouée ; ce n'est pas une consommation réelle de 1 Go.
</div>

## Invoquer directement

L'invocation directe envoie un `SQSEvent` construit à la main. La fonction traite l'emprunt E-800 et met à jour DynamoDB.

@@cmd ch07/02-invocation@@

La réponse `{"traites":1,"dejaTraites":0}` est une chaîne JSON, car le handler renvoie `String`. L'emprunt passe à `RETOURNE`, `traitements=1`, avec un `traiteLe`. Les journaux montrent le `START`, la ligne `traite E-800`, le bilan et le `REPORT`.

L'invocation directe recrée l'emprunt avant l'appel (le code de l'atelier le fait), donc elle ne teste pas l'idempotence. C'est volontaire : le chapitre 9 teste le rejeu par un second dépôt S3, sans recréer l'item. Une fonction doit être testée avec les deux chemins : événement neuf et événement rejoué.

## Brancher la file

Une source d'événements SQS relie la file à la fonction. Lambda lit les messages par lots, les transmet au handler et supprime ceux qui ont réussi. En cas d'échec, il réessaie selon la configuration de la file et de la source.

@@frag java fr/exemple/bibliotheque/cloud/Fonctions.java|public void declencher|public List<String> journaux@@

@@cmd ch07/03-trigger@@

La source est `Enabled`, liée à `emprunts-file`, avec un lot de 1. Un lot de 1 simplifie le diagnostic : un message, un appel, une erreur claire. En production, on augmente le lot pour le débit, mais un échec dans un lot peut provoquer le retraitement de tout le lot ; l'idempotence reste indispensable.

<div class="box piege" markdown="1">
Piège — l'endpoint inaccessible depuis la fonction

La fonction tourne dans un conteneur LocalStack, pas dans la JVM de l'atelier. Elle ne peut pas joindre `127.0.0.1:4566` : ce serait elle-même. L'atelier lui donne `LOCALSTACK_ENDPOINT=http://host.docker.internal:4566`, l'adresse de l'hôte vue depuis le conteneur. Sur Linux, cette adresse n'existe pas ; il faut l'IP de la passerelle Docker ou un réseau partagé. C'est une des différences entre LocalStack et AWS, où l'endpoint est simplement le service régional.
</div>

## Le handler

Le handler ignore le `TestEvent` que S3 envoie lors de la configuration des notifications. Il accepte deux formes : un message SQS qui contient directement l'emprunt, ou un message qui contient un événement S3 ; dans ce cas, il lit l'objet dans S3 avant de parser l'emprunt.

@@frag java fr/exemple/bibliotheque/cloud/FonctionRetour.java|public String handleRequest|private Emprunt extraire@@

Cette double forme est utile pour les tests et pour la chaîne réelle. Elle montre aussi une règle : un handler doit être tolérant sur l'enveloppe, strict sur le contenu. Si l'emprunt est inconnu, la fonction lève une exception ; le message ira en lettre morte après les tentatives.

## TP guidé

1. Modifiez la mémoire à 512 Mo, redéployez et invoquez. Le cold start change-t-il ?
2. Provoquez une `ClassNotFoundException` en déplaçant le jar à la racine du zip. Lisez le journal d'erreur.
3. Envoyez un message SQS invalide dans `emprunts-file` et observez les tentatives puis la lettre morte.
4. Ajoutez une variable d'environnement `NIVEAU=debug` et loguez-la. Redéployez.
5. Pourquoi l'invocation directe ne passe-t-elle pas par la file ?

## Exercices

1. Pourquoi le jar doit-il être dans `lib/` ?
2. Quelle est la différence entre une invocation directe et une source d'événements SQS ?
3. Pourquoi le handler ignore-t-il `s3:TestEvent` ?
4. Pourquoi `127.0.0.1` ne fonctionne-t-il pas depuis la fonction ?
5. Un lot de 10 messages échoue au sixième. Que se passe-t-il ?

## À retenir

- Une fonction Lambda est sans état et facturée au temps d'exécution.
- Le zip Java contient le fat jar dans `lib/`.
- Le code est déposé dans S3, puis référencé par la fonction.
- Une source d'événements SQS lie une file à la fonction.
- Le handler tolère l'enveloppe, valide le contenu, et doit être idempotent.

# IAM : deux identités, deux besoins {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer un rôle et un utilisateur ;
- écrire une politique de confiance et une politique de permissions ;
- appliquer le moindre privilège à la fonction et à la publication ;
- vérifier la structure des politiques et connaître la limite de LocalStack.
</div>

## Identité et permission

IAM répond à deux questions : **qui** appelle, et **à quoi** a-t-il droit. Un **utilisateur** représente une application ou une personne avec des identifiants durables. Un **rôle** est endossé temporairement par un service ou un utilisateur ; il n'a pas de mot de passe, seulement une politique de confiance qui dit qui peut l'endosser.

La fonction Lambda a besoin d'un rôle : Lambda l'endosse pour écrire ses journaux, lire un objet S3 et mettre à jour DynamoDB. L'utilisateur `ci-publication` a besoin de déposer des exports dans S3, mais pas de supprimer des objets. Deux identités, deux besoins, deux politiques.

@@fig iam|Le rôle de la fonction et l'utilisateur de publication : des permissions précises, sans joker.@@

## Le rôle de la fonction

La politique de confiance autorise le service `lambda.amazonaws.com` à endosser le rôle. Sans elle, Lambda ne peut pas utiliser le rôle, même si les permissions sont correctes. C'est une erreur fréquente : on copie une politique de permissions et l'on oublie la confiance.

@@frag java fr/exemple/bibliotheque/cloud/Politiques.java|public static String roleLambda|public static String utilisateurPublication@@

Trois permissions, trois ressources précises : les journaux du groupe `/aws/lambda/bibliotheque-retours`, la table `bibliotheque_emprunts` pour `UpdateItem` et `GetItem`, et les objets `retours/*` pour `GetObject`. Aucune action `*`, aucune ressource `*`.

La fonction n'a pas besoin de `PutItem`, ni de `DeleteItem`, ni de `Scan`. Elle ne doit pas pouvoir lire tout le bucket. Si un jour elle doit écrire un accusé de réception dans S3, il faudra ajouter une permission explicite sur un préfixe précis.

## L'utilisateur de publication

L'utilisateur de CI dépose des exports. La politique autorise `s3:PutObject` sur `exports/*` et refuse explicitement `s3:DeleteObject` sur tout le bucket. Le `Deny` explicite est important : il l'emporte sur un `Allow` éventuel.

@@frag java fr/exemple/bibliotheque/cloud/Politiques.java|public static String utilisateurPublication|private Politiques()@@

La clé d'accès est créée par l'atelier et écrite dans `target/ci-access-key.txt`. Seul l'identifiant de clé est affiché ; le secret n'est jamais imprimé. `target/` est ignoré par Git. En production, on ne crée pas de clé durable pour une CI : on utilise un rôle OpenID Connect, ou au minimum une clé à rotation courte stockée dans un coffre.

## Créer et vérifier

@@cmd ch08/01-role@@

La politique de confiance et la politique de permissions sont affichées en JSON lisible. Les documents sont encodés en URL par l'API IAM ; l'atelier les décode avant de les parser. C'est un détail qui piège : un `GetRolePolicy` brut renvoie `%7B`, pas `{`.

@@cmd ch08/02-utilisateur@@

L'utilisateur `ci-publication` existe, avec une clé `LKIAQAAAAAAANA2GDDF5`. Ce n'est pas un secret réel : c'est une clé LocalStack, et l'identifiant seul ne permet rien. Le secret est dans le fichier ignoré. La politique montre l'autorisation d'écriture et le refus de suppression.

## La matrice des droits

La commande d'audit liste les identités, les clés, puis résume les permissions et tente un essai réel avec la clé limitée.

@@cmd ch08/03-audit@@

Le résumé confirme les trois permissions du rôle, les deux instructions de l'utilisateur, et l'absence de joker. L'essai réel est plus intéressant : le `PutObject` est autorisé, mais le `DeleteObject` est **accepté** alors que la politique le refuse. LocalStack Community ne fait pas respecter IAM. Ce n'est pas un bug de la politique : c'est une limite du simulateur.

<div class="box piege" markdown="1">
Piège — croire qu'un test local prouve la sécurité

Un `DeleteObject` accepté par LocalStack ne prouve pas que la politique est mauvaise. Inversement, un `PutObject` accepté ne prouve pas qu'il le sera sur AWS. La structure de la politique se vérifie localement ; l'application réelle demande un compte AWS, ou LocalStack Pro avec l'application IAM activée. Écrivez la politique au moindre privilège, puis testez-la dans un compte de test isolé.
</div>

Pour aller plus loin, on peut vérifier la politique avec un linter (par exemple `iam-policy-validator`), ou utiliser IAM Access Analyzer sur AWS. Un `Deny` explicite sur `DeleteObject` est une ceinture et des bretelles : même si un `Allow` large est ajouté plus tard, la suppression reste refusée.

## TP guidé

1. Ajoutez `dynamodb:PutItem` à la politique du rôle, redéployez, et vérifiez que la fonction peut créer un item. Est-ce nécessaire ?
2. Retirez `s3:GetObject` et invoquez la fonction avec un événement S3. Que se passe-t-il sur AWS ? Sur LocalStack ?
3. Créez un second utilisateur `lecture-exports` avec `s3:GetObject` sur `exports/*` seulement. Écrivez sa politique.
4. Pourquoi une politique de confiance est-elle séparée des permissions ?
5. Pourquoi les clés durables sont-elles déconseillées pour une CI ?

## Exercices

1. Quelle est la différence entre un utilisateur et un rôle ?
2. Que se passe-t-il si la politique de confiance est absente ?
3. Pourquoi un `Deny` explicite est-il plus fort qu'un `Allow` ?
4. Pourquoi LocalStack Community n'applique-t-il pas IAM ?
5. Pourquoi ne jamais écrire le secret d'une clé dans un journal ?

## À retenir

- Un rôle est endossé temporairement ; un utilisateur a des identifiants durables.
- La politique de confiance dit qui peut endosser le rôle.
- Le moindre privilège nomme les actions et les ressources précises.
- Un `Deny` explicite l'emporte sur tout `Allow`.
- LocalStack Community ne fait pas respecter IAM : la structure se teste, pas l'application.

# La chaîne complète, idempotente {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relier S3, SQS, Lambda et DynamoDB par des notifications ;
- suivre un retour de bout en bout et prouver l'état final ;
- rendre le traitement idempotent avec une condition ;
- rejouer le même dépôt et constater l'absence de double effet.
</div>

## Le scénario

Un adhérent rend un livre. L'application écrit un fichier `retours/E-900.json` dans S3. S3 notifie `emprunts-file`. Lambda lit le message, récupère l'objet, met à jour l'emprunt dans DynamoDB. Le statut passe de `EN_COURS` à `RETOURNE`, et un compteur `traitements` s'incrémente une seule fois.

@@fig chaine|Un dépôt S3 déclenche la file, la fonction met à jour DynamoDB ; le rejeu ne double pas le compteur.@@

Cette chaîne est volontairement event-driven. Elle découple le dépôt du traitement : l'application qui dépose le retour n'attend pas la mise à jour. Elle introduit aussi de nouveaux risques : doublons de notification, ordre, messages perdus, fonctions en échec. Les chapitres précédents ont préparé les réponses.

## Brancher les notifications

S3 peut envoyer des notifications vers SQS, SNS ou Lambda. L'atelier configure deux files : `depots/` vers `depots-file`, `retours/` vers `emprunts-file`. Les filtres de préfixe évitent d'envoyer tout le catalogue dans la file des retours.

@@frag java fr/exemple/bibliotheque/cloud/Stockage.java|public void configurerNotifications|public void supprimer@@

@@cmd ch09/01-notification@@

Deux configurations apparaissent, chacune avec `s3:ObjectCreated:*` et un filtre de préfixe. La configuration est un document unique : un `putBucketNotificationConfiguration` remplace l'ensemble. Pour ajouter une notification, il faut relire, modifier, réécrire, pas ajouter un élément isolé.

S3 envoie aussi un `TestEvent` lors de la configuration. Il arrive dans les files et le handler l'ignore. C'est pour cela que `depots-file` contient un message visible au bilan du chapitre 10 : personne ne consomme cette file de démonstration. Ce n'est pas une fuite, c'est un événement de test laissé en place.

## Dérouler la chaîne

La commande crée l'emprunt E-900 en `EN_COURS`, dépose l'objet dans S3, puis attend que DynamoDB passe à `RETOURNE`.

@@cmd ch09/02-chaine@@

Le dépôt est `retours/E-900.json`. L'emprunt passe à `RETOURNE`, avec `traitements=1` et un `traiteLe`. Le journal montre `traite E-900 (isbn 9780000000042)`. Le délai entre le dépôt et la mise à jour est de quelques secondes : S3 notifie, SQS stocke, Lambda est invoquée, DynamoDB répond.

Le champ `expireLe` vaut `1796896800`, soit le 10 décembre 2026 à 10 h UTC, un jour après `retourLe`. Le TTL supprimera l'emprunt plus tard ; il ne gêne pas la lecture immédiate.

## Idempotence

Une notification S3 peut être livrée plusieurs fois, SQS livre au moins une fois, et Lambda peut réessayer. Le traitement doit donc pouvoir être rejoué sans doubler l'effet. La condition `attribute_exists(empruntId) AND attribute_not_exists(traiteLe)` garantit qu'un emprunt existant et non encore traité passe à `RETOURNE` ; un emprunt déjà traité échoue proprement et n'incrémente pas le compteur.

@@frag java fr/exemple/bibliotheque/cloud/FonctionRetour.java|private String traiter|EOF@@

La seconde dépôt du même objet déclenche à nouveau la chaîne. La fonction retrouve l'emprunt, la condition échoue, et elle journalise `deja traite E-900` sans modifier l'item.

@@cmd ch09/03-idempotence@@

Le `traiteLe` est identique à celui du premier traitement, et `traitements` reste à 1. Les journaux contiennent les deux lignes : `traite E-900` puis `deja traite E-900`. C'est la preuve que le rejeu est sans effet.

L'idempotence ne vient pas de SQS ni de Lambda : elle vient de la **condition métier**. La condition utilise `traiteLe` comme marqueur. Si l'on voulait autoriser un second retour après une nouvelle période d'emprunt, il faudrait un identifiant de retour distinct, pas seulement l'empruntId.

<div class="box piege" markdown="1">
Piège — idempotent mais pas atomique

La condition rend l'écriture atomique, mais elle ne rend pas la chaîne entière atomique. Si la fonction met à jour DynamoDB puis échoue avant de supprimer le message SQS, le message revient ; la condition empêche le double comptage, mais la fonction réexécute la lecture S3 et le parsing. C'est acceptable ici. Pour des effets externes (envoyer un courriel, débiter une carte), il faut un journal d'idempotence et une transaction de compensation.
</div>

## TP guidé

1. Modifiez le filtre de notification pour inclure `livres/`. Déposez un livre et observez la file des retours. Pourquoi est-ce dangereux ?
2. Déposez deux retours différents E-901 et E-902. Vérifiez que les deux emprunts passent à `RETOURNE`.
3. Provoquez une erreur dans la fonction (ISBN inconnu), observez les tentatives et la lettre morte de `emprunts-file`. Attention : la file doit avoir une DLQ.
4. Rejouez E-900 trois fois. Combien de fois `traitements` augmente-t-il ?
5. Pourquoi le `TestEvent` de S3 ne doit-il pas être traité comme un emprunt ?

## Exercices

1. Pourquoi une notification S3 peut-elle arriver deux fois ?
2. Quelle condition garantit l'idempotence ? Expliquez chaque partie.
3. Pourquoi `traitements` est-il incrémenté avec `if_not_exists` ?
4. Que se passe-t-il si la fonction échoue après l'update mais avant la suppression SQS ?
5. Pourquoi la chaîne n'est-elle pas « exactement une fois » de bout en bout ?

## À retenir

- S3 notifie par préfixe ; la configuration est un document unique.
- La chaîne S3 → SQS → Lambda → DynamoDB est asynchrone.
- L'idempotence vient d'une condition métier atomique.
- `traitements` et `traiteLe` prouvent qu'un rejeu n'a pas doublé l'effet.
- Le `TestEvent` de S3 est ignoré, mais il reste dans les files non consommées.

# Bilan et porte de vérification {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire l'état final des ressources ;
- comprendre les six contrôles de la porte ;
- distinguer ce qui est prouvé localement de ce qui ne l'est pas ;
- savoir ce qu'il faudrait changer pour passer sur AWS.
</div>

## L'état final

Après neuf chapitres, le banc contient 60 livres, un retour S3, deux emprunts et une fonction active. La file `depots-file` garde le `TestEvent` de S3 ; les autres files sont vides.

@@cmd ch10/01-bilan@@

Deux emprunts : E-800, créé par l'invocation directe du chapitre 7, et E-900, créé par la chaîne du chapitre 9. Un seul retour S3 (`retours/E-900.json`), car le second dépôt a écrasé le même objet. La fonction a un déclencheur SQS. Le code pèse 24 827 314 octets.

Le `TestEvent` visible dans `depots-file` est un rappel utile : une file sans consommateur garde ses messages. En production, on supprimerait la notification de démonstration ou l'on consommerait la file. Ici, elle fait partie du décor et n'empêche pas la porte.

## La porte

La porte exécute six affirmations indépendantes. Elle ne lit pas les sorties du livre : elle interroge les services.

@@cmd ch10/02-porte@@

Chaque contrôle vérifie un maillon :

1. **objet S3** : la clé existe, le contenu est lisible, le titre est celui de la version courante ;
2. **table** : 60 livres, et le livre 42 est lisible par sa clé composite ;
3. **files** : la politique de redrive est présente, la file principale et la DLQ sont vides ;
4. **lambda** : la fonction est active et le journal contient `traite E-900` ;
5. **iam** : le rôle a les permissions attendues, l'utilisateur a un `Deny` de suppression ;
6. **chaîne** : E-900 est `RETOURNE`, `traitements=1`, et le rejeu est ignoré.

La porte affiche `6/6`. Elle ne vérifie pas que la politique IAM est appliquée, seulement sa structure, pour la raison vue au chapitre 8. Elle ne vérifie pas non plus la durabilité, la latence ou la facturation : ce sont des propriétés d'AWS, pas de LocalStack.

<div class="box clair" markdown="1">
En clair

Une porte de vérification n'est pas une décoration de fin de livre. C'est un test d'intégration qui rassemble les invariants du système. Si un chapitre casse un invariant, la porte échoue. Elle doit rester exécutable après chaque modification, comme une suite de tests.
</div>

## Ce que le parcours a changé

Au début, « cloud » ressemble à une liste de services. À la fin, c'est une chaîne de responsabilités. S3 garde les faits bruts ; SQS absorbe les pics et les pannes ; Lambda applique une règle ; DynamoDB conserve l'état ; IAM limite les dégâts. Chaque service a un rôle, et chaque rôle a un coût.

Les erreurs les plus instructives ne sont pas dans les API. Elles sont dans les **invariants** : un message peut arriver deux fois, une URL peut expirer, une transaction peut échouer, une politique peut être trop large, une fonction peut redémarrer. Le code qui tient compte de ces invariants est plus simple que le code qui les ignore, parce qu'il n'essaie pas de faire semblant que le réseau est fiable.

## Et après

Pour passer sur AWS, il faudrait :

- remplacer l'endpoint LocalStack par les endpoints régionaux et utiliser un vrai compte ;
- créer les ressources avec CloudFormation, Terraform ou CDK, pas avec un script Java ;
- activer le chiffrement avec des clés gérées, les journaux centralisés et les alarmes ;
- revoir les politiques IAM avec Access Analyzer et supprimer les clés durables ;
- tester les limites de débit, la reprise après panne et les coûts.

Le code de l'atelier n'est pas prêt pour la production, et ce n'est pas son but. Il est prêt pour comprendre. La prochaine étape naturelle est l'infrastructure as code : décrire ce banc dans un fichier, le recréer à l'identique, puis le détruire sans oublier une ressource.

## TP guidé

1. Rejouez `python executer.py` et vérifiez que la porte affiche de nouveau `6/6`.
2. Modifiez la porte pour ajouter un septième contrôle : le nombre de déclencheurs SQS de la fonction.
3. Provoquez une panne : supprimez la politique de redrive de `emprunts-file`, puis envoyez un message invalide. Que se passe-t-il après deux tentatives ?
4. Décrivez les ressources en Compose ou en Terraform. Combien de lignes pour reproduire le banc ?
5. Pourquoi la porte ne peut-elle pas prouver que la politique IAM sera appliquée sur AWS ?

## Exercices

1. Pourquoi la porte vérifie-t-elle la structure IAM et non son application ?
2. Pourquoi `depots-file` contient-elle un message au bilan ?
3. Quel contrôle de la porte échouerait si l'on supprimait `traitements` de la condition ?
4. Pourquoi le second dépôt de E-900 ne crée-t-il pas un second objet S3 ?
5. Citez trois propriétés d'AWS que LocalStack ne prouve pas.

## À retenir

- La porte rassemble six invariants exécutables.
- Elle interroge les services, pas les sorties du livre.
- La structure IAM se vérifie localement ; l'application demande AWS.
- Une chaîne asynchrone se juge sur son état final et son idempotence.
- Le passage en production demande infrastructure as code, sécurité et observabilité.

# Annexe A — Corrigés des exercices {.annexe}

## Chapitre 1

1. LocalStack sert les buckets en style chemin ; `forcePathStyle` évite une résolution DNS de sous-domaine inexistante.
2. Non : c'est le compte par défaut du simulateur, sans valeur secrète. Les identifiants `test`/`test` non plus.
3. Le client peut appeler un service encore initialisé et recevoir une erreur de connexion. `--wait` attend le healthcheck.
4. Mêmes clés et mêmes titres à chaque campagne, donc sorties reproductibles et corrections stables ; les comparaisons entre chapitres restent valides.
5. Non : le mode à la demande facture les lectures et écritures ; il faut surveiller les volumes, les scans et les index.

## Chapitre 2

1. Oui, une clé peut contenir espaces et Unicode ; l'URL doit les encoder pour rester valide.
2. Non : `head-object` renvoie les en-têtes (taille, type, métadonnées, version) sans le corps.
3. Le contenu a changé (titre d'édition) et la sérialisation JSON peut varier ; la taille n'est pas une identité.
4. Signée, pas chiffrée : la signature protège l'intégrité et l'expiration, pas la confidentialité du contenu.
5. S3 ajoute un marqueur de suppression ; l'objet disparaît des listages ordinaires, les versions restent.

## Chapitre 3

1. Parce que les requêtes sont « les livres d'un genre » et « un livre par genre + ISBN » ; `isbn` seul ne sert pas de partition.
2. Une partition qui reçoit beaucoup plus de lectures/écritures que les autres ; un genre dominant concentre la charge.
3. Oui, `Query` parcourt la partition ; `limit` réduit la réponse mais pas forcément la lecture interne, et la pagination continue avec `LastEvaluatedKey`.
4. L'index est mis à jour de façon asynchrone ; une lecture immédiate peut voir l'ancien état.
5. Pour un export, un contrôle de cohérence ou une opération hors ligne ; jamais pour une requête utilisateur.

## Chapitre 4

1. Une condition protège une écriture ; une transaction protège plusieurs écritures en tout ou rien.
2. Parce qu'il ne bloque pas et échoue proprement ; le coût d'un conflit est faible quand ils sont rares.
3. Les autres écritures ne sont plus détectées : le verrou ne protège que les writers qui l'incrémentent.
4. Non : il nettoie en arrière-plan, généralement sous 48 h ; l'item peut rester lisible après expiration.
5. Non : une transaction DynamoDB reste dans une région et ne dure pas le temps d'un appel externe.

## Chapitre 5

1. « Au moins une fois » peut livrer des doublons ; « exactement une fois » exige une idempotence de bout en bout, que SQS ne fournit pas seul.
2. C'est le jeton qui autorise la suppression du message reçu ; il change à chaque réception.
3. Sinon le message redevient visible pendant le traitement et un second consommateur le prend.
4. Il reste dans la file et sera repris indéfiniment, bloquant les suivants ; sans DLQ, il n'y a pas de sortie.
5. La fenêtre FIFO est de cinq minutes et ne couvre pas les effets externes ; il faut une condition métier.

## Chapitre 6

1. Une erreur transitoire disparaît au réessai ; un poison échoue toujours, souvent à cause du contenu.
2. Parce qu'elle contient des messages métier non traités ; sans alerte ni rejeu, ils sont perdus.
3. Le message passe en lettre morte dès la première réception non supprimée.
4. Un rejeu peut se produire plusieurs fois ; sans idempotence, l'effet est doublé.
5. Oui, pour les messages qui échouent même après rejeu ; cela évite une boucle infinie.

## Chapitre 7

1. Le chargeur de classes de Lambda cherche les dépendances dans `lib/` ; à la racine, le jar n'est pas trouvé.
2. L'invocation directe appelle la fonction avec un payload arbitraire ; la source SQS lit la file et gère les lots, les réessais et la suppression.
3. Parce que S3 l'envoie lors de la configuration et qu'il ne contient pas d'emprunt.
4. Dans le conteneur, `127.0.0.1` désigne le conteneur lui-même ; l'hôte est `host.docker.internal` sous Docker Desktop.
5. Lambda réessaie le lot entier selon la configuration ; les messages déjà traités doivent être idempotents.

## Chapitre 8

1. Un utilisateur a des identifiants durables ; un rôle est endossé temporairement par un principal autorisé.
2. Le rôle ne peut pas être endossé : Lambda ne peut pas l'utiliser, même avec les bonnes permissions.
3. Un `Deny` explicite l'emporte toujours ; il protège même si un `Allow` large est ajouté plus tard.
4. Son mode Community simule les API mais n'applique pas les décisions IAM ; Pro ou AWS le font.
5. Parce qu'un journal est souvent lisible par beaucoup et conservé ; le secret doit rester dans un coffre.

## Chapitre 9

1. Les notifications S3 et SQS sont au moins une fois ; un rejeu après échec est normal.
2. `attribute_exists(empruntId)` vérifie que l'emprunt existe ; `attribute_not_exists(traiteLe)` vérifie qu'il n'a pas déjà été traité.
3. Pour initialiser le compteur à 0 s'il manque, puis ajouter 1 ; sans cela, l'update échouerait sur un item ancien.
4. Le message revient et la fonction réexécute la lecture et le parsing ; la condition empêche le double comptage.
5. Parce que SQS et Lambda garantissent au moins une fois ; l'« exactement une fois » est obtenu par l'idempotence applicative, pas par le transport.

## Chapitre 10

1. Parce que LocalStack Community n'applique pas IAM ; seule la structure est vérifiable localement.
2. Le `TestEvent` envoyé par S3 lors de la configuration n'est consommé par personne.
3. Le contrôle 6 : `traitements` pourrait augmenter et le rejeu ne serait plus ignoré.
4. La clé S3 est la même (`retours/E-900.json`) : le second dépôt crée une nouvelle version, pas un second objet.
5. La durabilité réelle, la latence réseau, la facturation, la réplication multi-régions et l'application IAM.

# Annexe B — Aide-mémoire {.annexe}

## Endpoint et identités

| Élément | Valeur |
|---|---|
| Endpoint | `http://127.0.0.1:4566` |
| Région | `eu-west-3` |
| Compte | `000000000000` |
| Identifiants | `test` / `test` |
| Bucket | `bibliotheque-cloud` |
| Table catalogue | `bibliotheque_livres` |
| Table emprunts | `bibliotheque_emprunts` |
| Fonction | `bibliotheque-retours` |

## Commandes de l'atelier

| Commande | Effet |
|---|---|
| `atelier sante` | endpoint, compte, ressources |
| `atelier preparer` | crée bucket, tables, files, rôle, 60 livres |
| `atelier objets` | dépose, relit et liste un livre |
| `atelier versions` | trois éditions et historique |
| `atelier presigner` | URL de 60 s et de 5 s |
| `atelier fiche <genre> <isbn>` | `GetItem` |
| `atelier genre <genre> [n]` | `Query` sur la partition |
| `atelier annee <annee>` | `Query` sur l'index |
| `atelier doublon` | insertion conditionnelle |
| `atelier versionner <genre> <isbn>` | verrou optimiste |
| `atelier transaction` | tout ou rien |
| `atelier envoyer <texte>` | message dans la file de démonstration |
| `atelier recevoir` | lecture et suppression |
| `atelier visibilite` | fenêtre de visibilité |
| `atelier fifo` | déduplication |
| `atelier pannes` | deux lectures puis DLQ |
| `atelier rejouer` | rejeu de la DLQ |
| `atelier iam-role` | rôle et politique |
| `atelier iam-utilisateur` | utilisateur et clé |
| `atelier iam-audit` | matrice et essai réel |
| `atelier lambda-deployer` | zip, S3, fonction |
| `atelier lambda-invoquer <id>` | invocation directe |
| `atelier lambda-trigger` | source SQS |
| `atelier lambda-journaux` | journaux CloudWatch |
| `atelier notifier` | notifications S3 |
| `atelier declencher <id>` | dépôt S3 d'un retour |
| `atelier attendre <id> [s]` | attente de l'état final |
| `atelier doublon-retour <id>` | rejeu idempotent |
| `atelier etat` | bilan |
| `atelier porte` | six contrôles |

## API AWS utiles

| Service | Appels |
|---|---|
| S3 | `CreateBucket`, `PutObject`, `GetObject`, `HeadObject`, `ListObjectsV2`, `ListObjectVersions`, `PutBucketNotificationConfiguration` |
| DynamoDB | `CreateTable`, `PutItem`, `GetItem`, `Query`, `UpdateItem`, `TransactWriteItems`, `UpdateTimeToLive` |
| SQS | `CreateQueue`, `SendMessage`, `ReceiveMessage`, `DeleteMessage`, `ChangeMessageVisibility`, `GetQueueAttributes` |
| Lambda | `CreateFunction`, `UpdateFunctionCode`, `Invoke`, `CreateEventSourceMapping`, `GetFunction` |
| IAM | `CreateRole`, `PutRolePolicy`, `CreateUser`, `PutUserPolicy`, `CreateAccessKey`, `GetRolePolicy` |

## Décisions de modélisation

| Question | Réponse |
|---|---|
| clé du catalogue | `genre` + `isbn` |
| index par année | `annee` + `isbn`, projection `ALL` |
| clé des emprunts | `empruntId` |
| TTL | `expireLe`, un jour après le retour |
| file des retours | standard, visibilité 30 s, DLQ après 2 |
| file de démonstration | standard, visibilité 2 s |
| file FIFO | `retours.fifo`, groupe `retours` |
| idempotence | `attribute_exists` + `attribute_not_exists(traiteLe)` |

# Annexe C — Sources {.annexe}

Le code complet vit dans `livres/code/bibliotheque-cloud`.

```text
bibliotheque-cloud/
  compose.yaml                 LocalStack 4.9.2, sept services, validation S3
  pom.xml                      Java 17, AWS SDK v2, Jackson, shade, assembly
  executer.py                  campagne : banc neuf, jar, 29 scripts, sorties
  outils.sh                    fonctions atelier, aws_q, joli, attendre
  chapitres/ch01..ch10/        29 scripts, un geste par script
  sorties/ch01..ch10/          sorties réelles de la campagne
  src/main/java/fr/exemple/bibliotheque/cloud/
    Config.java                endpoint, région, identifiants, clients
    Livre.java                 record du catalogue
    Emprunt.java               record d'un emprunt
    CleObjet.java              conventions de clés S3
    Generateur.java            catalogue déterministe
    Stockage.java              S3 : dépôt, versions, présigné, notifications
    DynamoBiblio.java          tables, lectures, conditions, transactions, TTL
    Files.java                 SQS : files, visibilité, FIFO, DLQ, rejeu
    Politiques.java            documents IAM
    Identites.java             rôles, utilisateurs, audit
    Fonctions.java             déploiement, invocation, source SQS, journaux
    FonctionRetour.java        handler Lambda idempotent
    Gate.java                  six contrôles
    Principal.java             interface en ligne de commande
  src/test/java/...            15 tests (clés, livres, emprunts, politiques)
```

## Rejouer la campagne

```bash
cd livres/code/bibliotheque-cloud
python executer.py
```

Le script supprime le volume LocalStack, démarre le conteneur, attend les sept services, construit le jar et les tests, exécute les 29 scripts dans l'ordre et arrête le banc. Les sorties sont dans `sorties/`, un fichier par script. La porte se rejoue avec `atelier porte` quand le banc tourne.

## Variables et ports

| Élément | Valeur | Variable |
|---|---|---|
| Endpoint | `http://127.0.0.1:4566` | `AWS_ENDPOINT_URL` |
| Région | `eu-west-3` | `AWS_REGION` |
| Compte | `000000000000` | — |
| Bucket | `bibliotheque-cloud` | `BUCKET` |
| Table livres | `bibliotheque_livres` | `TABLE_LIVRES` |
| Table emprunts | `bibliotheque_emprunts` | `TABLE_EMPRUNTS` |
| Fonction | `bibliotheque-retours` | `FONCTION` |

## Ce que ce tome n'a pas copié

Les œuvres présentes dans `Assets/` ont servi de références de plan et de style. Aucun texte, exemple ou jeu de données n'en a été recopié. Le catalogue, les titres, les emprunts et les identifiants sont produits par `Generateur.java`. Les références techniques sont citées dans le corps du texte ; toutes les sorties imprimées viennent de la campagne décrite ci-dessus.



