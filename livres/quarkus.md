% Apprendre Quarkus
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Apprendre Quarkus<br>une API REST de A à Z</div>
  <div class="s">Projet, mode dev, REST et JSON, injection CDI, Dev Services,<br>Hibernate ORM, Panache (Active Record et Repository), tests et mise en production</div>
  <div class="rule"></div>
  <div class="m">Java 17 (LTS) · Quarkus 3.27 (LTS) · PostgreSQL · Docker<br>Projet fil rouge : l'API de la bibliothèque, suite du livre <em>Core Java</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre fait suite à *Core Java : des fondations aux nouveautés modernes*. Il suppose que vous savez écrire des classes, des interfaces, des records, des lambdas et des streams, et que vous avez déjà vu des annotations. Pas besoin de connaître Java EE : quand une notion en vient, elle est expliquée.

Chaque chapitre suit le même plan que dans le premier livre : **Objectifs**, **En clair**, explications et schémas, **Piège**, **Et dans Java EE ?**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire des commandes et des propriétés en **annexe B**, et la liste des guides officiels utilisés en **annexe C**.

<div class="box piege" markdown="1">
Versions utilisées dans ce livre

Tout le livre utilise **Java 17** et **Quarkus 3.27**, deux versions LTS (*Long Term Support*). Les guides en ligne de quarkus.io décrivent la dernière version, **Quarkus 4**, qui exige Java 21. Les deux versions se ressemblent beaucoup ; les petites différences sont signalées dans le texte et récapitulées en annexe C. Si vous suivez un guide en ligne, gardez ce tableau sous la main.
</div>

Tout le code du livre a été compilé et testé avec ces versions : le projet fil rouge complet accompagne le livre, dans le dossier `code/bibliotheque-quarkus`.

## Sommaire

<div class="toc">
<p class="tp-part">Pour démarrer</p>
<p><span class="n">0</span>L'atelier Quarkus : installer et outiller son poste</p>
<p><span class="n">1</span>Premier projet : créer, lancer, tester</p>
<p class="tp-part">Construire une API</p>
<p><span class="n">2</span>Une API REST qui parle JSON</p>
<p><span class="n">3</span>L'injection de dépendances avec CDI</p>
<p class="tp-part">Les données</p>
<p><span class="n">4</span>Dev Services : une base de données sans rien installer</p>
<p><span class="n">5</span>Hibernate ORM : des objets dans des tables</p>
<p><span class="n">6</span>Panache : Active Record ou Repository</p>
<p class="tp-part">Tout assembler</p>
<p><span class="n">7</span>Projet final : l'API de la bibliothèque</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : commandes et propriétés</p>
<p><span class="n">C</span>Quarkus 3.27 et les guides en ligne · sources</p>
</div>

## Le projet fil rouge

Dans le livre *Core Java*, la bibliothèque vivait en mémoire. Ici, elle devient une **API REST** : un programme que d'autres programmes (une application web, une application mobile) appellent par HTTP pour lister les livres, inscrire un membre, emprunter, rendre. Les données sont rangées dans une vraie base **PostgreSQL**.

| Chapitre | Ce que la bibliothèque y gagne |
|---|---|
| 1 | un projet Quarkus qui répond « Bienvenue à la bibliothèque » |
| 2 | les livres et les membres accessibles en JSON (en mémoire) |
| 3 | les briques du service d'emprunt, assemblées par CDI |
| 4 – 5 | une base PostgreSQL et des entités JPA |
| 6 | des requêtes simples avec Panache |
| 7 | les emprunts, les retards, les pénalités, les tests et la production |

</section>

# L'atelier Quarkus : installer et outiller son poste {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'est Quarkus et ce qui le distingue d'un serveur Java EE ;
- installer et vérifier les outils : JDK 17, Maven, Docker, un IDE avec son extension Quarkus ;
- savoir ce qu'est une **extension** Quarkus.
</div>

<div class="box clair" markdown="1">
En clair

**Quarkus** est un framework Java pour écrire des services web (API REST, microservices). Il reprend les standards que vous croiserez en entreprise (REST, CDI, JPA, Bean Validation), mais il fait l'essentiel de son travail **au moment de la compilation** au lieu de le faire au démarrage. Résultat : une application qui démarre en une ou deux secondes, consomme peu de mémoire, et un mode développement où chaque modification est prise en compte sans redémarrage.
</div>

## Quarkus et Java EE : où se fait le travail ?

<figure>
<svg viewBox="0 0 640 230" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<text x="160" y="18" text-anchor="middle" font-weight="bold">Serveur Java EE classique</text>
<text x="480" y="18" text-anchor="middle" font-weight="bold">Quarkus</text>
<g fill="#f4f5f7" stroke="#8a96a3"><rect x="20" y="30" width="280" height="40" rx="5"/><rect x="340" y="30" width="280" height="85" rx="5" fill="#f1faf3" stroke="#2e9b4f"/></g>
<text x="160" y="55" text-anchor="middle">compilation : <tspan font-weight="bold">.java → .class → .war</tspan></text>
<text x="480" y="50" text-anchor="middle">compilation (<tspan font-weight="bold">build</tspan>) :</text>
<text x="480" y="68" text-anchor="middle" font-size="11">lire les annotations · trouver les beans</text>
<text x="480" y="84" text-anchor="middle" font-size="11">préparer Hibernate · vérifier les injections</text>
<text x="480" y="102" text-anchor="middle" font-size="11" fill="#1f7a3b">→ erreurs détectées dès le build</text>
<g fill="#fff3f0" stroke="#d9472b"><rect x="20" y="85" width="280" height="85" rx="5"/></g>
<text x="160" y="107" text-anchor="middle">démarrage du serveur :</text>
<text x="160" y="125" text-anchor="middle" font-size="11">scanner les classes · lire les annotations</text>
<text x="160" y="141" text-anchor="middle" font-size="11">par réflexion · préparer Hibernate…</text>
<text x="160" y="159" text-anchor="middle" font-size="11" fill="#b3341b">→ à refaire à CHAQUE démarrage</text>
<g fill="#eef6ff" stroke="#2f7ed8"><rect x="20" y="185" width="280" height="34" rx="5"/><rect x="340" y="130" width="280" height="40" rx="5"/></g>
<text x="160" y="207" text-anchor="middle">l'application répond enfin</text>
<text x="480" y="155" text-anchor="middle">démarrage : presque rien à faire → <tspan font-weight="bold">≈ 1 s</tspan></text>
</svg>
<figcaption>Figure 0.1 — Le même travail, fait une fois pour toutes au build par Quarkus, au lieu d'être refait à chaque démarrage.</figcaption>
</figure>

Autre différence : il n'y a **pas de serveur à installer**. Une application Quarkus embarque son propre serveur HTTP. On la lance comme n'importe quel programme Java, avec `java -jar`.

## Les outils à installer

| Outil | Pourquoi | Vérification |
|---|---|---|
| **JDK 17** | compiler et exécuter le code | `java -version` affiche `17` |
| **Maven 3.9** | construire le projet (un *wrapper* `mvnw` est aussi fourni dans chaque projet) | `mvn -v` |
| **Docker Desktop** | faire tourner PostgreSQL automatiquement (chapitre 4) | `docker version` |
| **IntelliJ IDEA** ou **VS Code** | écrire le code | — |
| Extension *Quarkus Tools* | complétion dans `application.properties`, lancement du mode dev | dans l'IDE |

Pour l'IDE, les guides officiels recommandent l'extension **Quarkus Tools for IntelliJ IDEA** (qui marche aussi avec l'édition Community gratuite) ou **Quarkus Tools for Visual Studio Code** (identifiant `redhat.vscode-quarkus`).

Il existe aussi un outil en ligne de commande, la **CLI Quarkus** (`quarkus create`, `quarkus dev`…), qui s'installe par exemple avec `choco install quarkus` ou `scoop install quarkus-cli` sous Windows. Elle est facultative : tout ce livre se fait avec Maven.

<div class="box piege" markdown="1">
Piège : un `JAVA_HOME` qui pointe dans le vide

Si `mvn` répond « JAVA_HOME is not defined correctly », la variable `JAVA_HOME` désigne un dossier qui n'existe pas (souvent après une mise à jour du JDK). Corrigez-la pour qu'elle pointe vers le dossier du JDK 17, par exemple `C:\Program Files\Java\jdk-17`, puis rouvrez le terminal.
</div>

## Les extensions

Une application Quarkus ne contient que ce dont elle a besoin. Chaque fonctionnalité est une **extension**, ajoutée comme une dépendance Maven :

| Extension | Apporte | Chapitre |
|---|---|---|
| `quarkus-rest-jackson` | les points d'accès REST, avec conversion JSON | 1, 2 |
| `quarkus-hibernate-validator` | la validation des données (`@NotBlank`…) | 2 |
| `quarkus-arc` | l'injection de dépendances (CDI), toujours présente | 3 |
| `quarkus-jdbc-postgresql` | le pilote PostgreSQL et les Dev Services | 4 |
| `quarkus-hibernate-orm-panache` | Hibernate ORM et Panache | 5, 6 |

<div class="box clair" markdown="1">
Et dans Java EE ?

Avec Java EE, on installe d'abord un serveur (WildFly…) qui contient **toutes** les implémentations, puis on y dépose un `.war`. Avec Quarkus, c'est l'inverse : l'application choisit ses extensions et embarque son serveur.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — Vérifier son poste

1. Dans un terminal, tapez `java -version`, `mvn -v` et `docker version`. Les trois doivent répondre sans erreur, avec Java 17.
2. Lancez Docker Desktop, puis `docker run hello-world` : le message « Hello from Docker! » confirme que Docker peut lancer des conteneurs.
3. Installez l'extension Quarkus Tools dans votre IDE.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Dans le tableau des outils, lequel n'est nécessaire qu'à partir du chapitre 4 ? Pourquoi ?
2. ★ Citez deux tâches qu'un serveur Java EE fait au démarrage et que Quarkus fait à la compilation.
3. ★★ Pourquoi une application Quarkus peut-elle être lancée avec un simple `java -jar`, alors qu'une application Java EE doit être déployée dans un serveur ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — La fiche d'installation

Rédigez une fiche d'une page pour un collègue qui arrive dans l'équipe : la liste des outils, les commandes de vérification et la sortie attendue de chacune, et les deux pièges les plus courants (`JAVA_HOME`, Docker non démarré).
</div>

<div class="box retenir" markdown="1">
À retenir

- Quarkus fait au **build** ce qu'un serveur Java EE fait au démarrage : démarrage rapide, erreurs détectées plus tôt.
- Une application Quarkus embarque son serveur : on la lance avec `java -jar`.
- Chaque fonctionnalité est une **extension**, ajoutée comme dépendance Maven.
- Il faut un JDK 17, Maven et, pour les Dev Services, Docker.
</div>

# Premier projet : créer, lancer, tester {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- générer un projet Quarkus et comprendre ses fichiers ;
- travailler en **mode dev** : rechargement à chaud, Dev UI, tests continus ;
- écrire un test `@QuarkusTest` avec RestAssured ;
- lire une valeur de configuration et fabriquer le jar exécutable.
</div>

<div class="box clair" markdown="1">
En clair

Un générateur crée le squelette du projet : un `pom.xml`, une première ressource REST et son test. Ensuite, le **mode dev** surveille vos fichiers : vous modifiez le code, vous rafraîchissez la page, et la modification est déjà prise en compte, sans relancer quoi que ce soit.
</div>

## Créer le projet

Le plugin Maven de Quarkus génère le projet. On lui précise la version de Quarkus et celle de Java :

```bash
mvn io.quarkus.platform:quarkus-maven-plugin:3.27.6.1:create \
    -DprojectGroupId=fr.exemple \
    -DprojectArtifactId=bibliotheque-quarkus \
    -DplatformVersion=3.27.6.1 \
    -DjavaVersion=17 \
    -Dextensions="rest-jackson,hibernate-validator"
```

Sous Windows **PowerShell**, écrivez tout sur une ligne et mettez chaque `-D…` entre guillemets :

```powershell
mvn io.quarkus.platform:quarkus-maven-plugin:3.27.6.1:create "-DprojectGroupId=fr.exemple" "-DprojectArtifactId=bibliotheque-quarkus" "-DplatformVersion=3.27.6.1" "-DjavaVersion=17" "-Dextensions=rest-jackson,hibernate-validator"
```

<div class="box piege" markdown="1">
Piège : le générateur qui choisit Quarkus 4 à votre place

Sans `-DplatformVersion=3.27.6.1`, le générateur prend la dernière version du catalogue en ligne (Quarkus 4), qui exige Java 21 : le projet ne compile pas avec votre JDK 17. Pour la même raison, `quarkus create app` (la CLI) et le site **code.quarkus.io** proposent par défaut Quarkus 4. Dans ce livre, utilisez la commande ci-dessus.
</div>

<figure>
<svg viewBox="0 0 640 225" xmlns="http://www.w3.org/2000/svg" font-family="Consolas, monospace" font-size="12">
<g fill="#1f2328"><text x="15" y="22" font-weight="bold">bibliotheque-quarkus/</text>
<text x="30" y="44">├── pom.xml</text><text x="30" y="66">├── mvnw, mvnw.cmd</text><text x="30" y="88">└── src/</text>
<text x="60" y="110">├── main/java/fr/exemple/GreetingResource.java</text>
<text x="60" y="132">├── main/resources/application.properties</text>
<text x="60" y="154">├── main/docker/Dockerfile.jvm …</text>
<text x="60" y="176">└── test/java/fr/exemple/GreetingResourceTest.java</text></g>
<g font-family="Segoe UI, Arial" font-size="11" fill="#555">
<text x="420" y="44">BOM Quarkus + extensions + plugin</text><text x="420" y="66">Maven « embarqué » (pas d'installation)</text>
<text x="420" y="110" fill="#1f7a3b">votre code</text><text x="420" y="132" fill="#1d5fae">la configuration</text>
<text x="420" y="154">pour fabriquer une image Docker</text><text x="420" y="176" fill="#8f6c00">les tests</text></g>
<text x="320" y="210" text-anchor="middle" font-family="Segoe UI, Arial" font-size="11" fill="#555">le dossier target/ apparaît après la première construction</text>
</svg>
<figcaption>Figure 1.1 — Ce que génère la commande de création.</figcaption>
</figure>

Dans le `pom.xml`, trois éléments comptent :

- le **BOM** `quarkus-bom`, importé dans `<dependencyManagement>` : il fixe la version de toutes les extensions, si bien que les dépendances Quarkus s'écrivent **sans numéro de version** ;
- les **extensions** (`quarkus-rest-jackson`, `quarkus-hibernate-validator`…) et les dépendances de test (`quarkus-junit5`, `rest-assured`) ;
- le **plugin** `quarkus-maven-plugin`, qui fait le travail de build de la figure 0.1.

La ressource générée est une classe Java ordinaire, annotée :

```java
@Path("/hello")
public class GreetingResource {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "Hello from Quarkus REST";
    }
}
```

## Le mode dev

```bash
./mvnw quarkus:dev          # Windows : mvnw.cmd quarkus:dev
```

Ouvrez `http://localhost:8080/hello` dans le navigateur. Puis, **sans arrêter Quarkus**, modifiez le texte renvoyé, enregistrez et rafraîchissez la page : la modification est là. Quarkus a recompilé le code à la requête suivante.

<figure>
<svg viewBox="0 0 640 140" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<g text-anchor="middle">
<rect x="15" y="40" width="130" height="50" rx="8" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="80" y="62" font-weight="bold">1. modifier</text><text x="80" y="79" font-size="11">et enregistrer</text>
<rect x="175" y="40" width="130" height="50" rx="8" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="240" y="62" font-weight="bold">2. rafraîchir</text><text x="240" y="79" font-size="11">le navigateur</text>
<rect x="335" y="40" width="130" height="50" rx="8" fill="#f6f1fb" stroke="#7b4bb3" stroke-width="2"/><text x="400" y="62" font-weight="bold">3. Quarkus</text><text x="400" y="79" font-size="11">recompile (1-6 s)</text>
<rect x="495" y="40" width="130" height="50" rx="8" fill="#f1faf3" stroke="#2e9b4f" stroke-width="2"/><text x="560" y="62" font-weight="bold">4. réponse</text><text x="560" y="79" font-size="11">à jour</text></g>
<g stroke="#555" stroke-width="2" fill="#555"><line x1="145" y1="65" x2="170" y2="65"/><polygon points="175,65 166,60 166,70"/><line x1="305" y1="65" x2="330" y2="65"/><polygon points="335,65 326,60 326,70"/><line x1="465" y1="65" x2="490" y2="65"/><polygon points="495,65 486,60 486,70"/>
<path d="M560 90 Q560 125 320 125 Q80 125 80 95" fill="none"/><polygon points="80,90 75,100 85,100"/></g>
<text x="320" y="20" text-anchor="middle" font-size="11" fill="#555">la boucle du mode dev : pas de redémarrage manuel</text>
</svg>
<figcaption>Figure 1.2 — Le rechargement à chaud (live reload).</figcaption>
</figure>

Pendant que le mode dev tourne :

- la **Dev UI**, à l'adresse `http://localhost:8080/q/dev-ui/`, présente les extensions, la configuration et, plus tard, la base de données ;
- la console attend des touches : **`r`** lance (ou relance) les tests en continu, **`s`** force un redémarrage complet, **`h`** affiche l'aide, **`q`** quitte ;
- un débogueur peut se connecter sur le port **5005**.

## Le premier test

Le générateur fournit aussi un test :

```java
@QuarkusTest
class GreetingResourceTest {

    @Test
    void testHelloEndpoint() {
        given()
          .when().get("/hello")
          .then()
             .statusCode(200)
             .body(is("Hello from Quarkus REST"));
    }
}
```

`@QuarkusTest` démarre l'application **avant** les tests, et RestAssured lui envoie de vraies requêtes HTTP : `given()` (préparer), `when().get(...)` (agir), `then()` (vérifier). On lance les tests avec `./mvnw test`, ou avec la touche `r` en mode dev.

Les tests utilisent par défaut le port **8081**. Si ce port est déjà pris sur votre poste (par une autre application), ajoutez `quarkus.http.test-port=0` dans `application.properties` : Quarkus choisira un port libre.

## La configuration

Le fichier `src/main/resources/application.properties` regroupe toute la configuration. On peut y ajouter ses propres clés :

```properties
bibliotheque.accueil=Bienvenue à la bibliothèque
```

puis les lire dans n'importe quel bean ou ressource avec `@ConfigProperty` :

```java
@ConfigProperty(name = "bibliotheque.accueil")
String accueil;
```

## Fabriquer et lancer le jar

```bash
./mvnw package                                   # compile, teste, fabrique
java -jar target/quarkus-app/quarkus-run.jar     # lance l'application
```

Le dossier `target/quarkus-app/` contient `quarkus-run.jar` et ses dépendances (`lib/`) : c'est ce dossier entier qu'on livre. Quarkus sait aussi produire un **exécutable natif** (`./mvnw package -Dnative`), qui démarre en quelques millisecondes ; il demande GraalVM et n'est pas traité dans ce livre.

<div class="box clair" markdown="1">
Et dans Java EE ?

Les annotations `@Path` et `@GET` sont exactement celles de JAX-RS (avec le préfixe `jakarta.` au lieu de `javax.`). Ce qui change, c'est tout le reste : pas de serveur à installer, pas de déploiement, et un rechargement à chaud au lieu d'un redéploiement.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — La bibliothèque dit bonjour

1. Créez le projet `bibliotheque-quarkus` avec la commande ci-dessus, puis ouvrez-le dans l'IDE.
2. Lancez `./mvnw quarkus:dev` et ouvrez `http://localhost:8080/hello`.
3. Sans arrêter le mode dev, changez le texte en « Bienvenue à la bibliothèque » et rafraîchissez la page.
4. Appuyez sur `r` dans la console : le test généré échoue, puisque le texte a changé. Corrigez la valeur attendue et vérifiez que le test repasse au vert.
5. Ouvrez la Dev UI (`/q/dev-ui/`) et repérez la liste des extensions.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Ajoutez à `GreetingResource` un point d'accès `GET /hello/{nom}` qui renvoie `Bonjour Awa !` pour `/hello/Awa`.
2. ★ Écrivez le test correspondant. *Résultat attendu :* `Tests run: 2, Failures: 0`.
3. ★★ Rendez le message d'accueil configurable avec la clé `bibliotheque.accueil` et `@ConfigProperty`. Changez la valeur dans `application.properties` en mode dev : que se passe-t-il ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Le compteur de visites

Créez un service `Accueil`, annoté `@ApplicationScoped`, qui compte les visites, et une ressource `GET /accueil` qui renvoie en JSON `{"message": "Bienvenue !", "visites": 3}`. Le compteur doit augmenter d'une unité à chaque appel. Écrivez un test qui appelle deux fois `/accueil` et vérifie que `visites` a augmenté de 1.
</div>

<div class="box retenir" markdown="1">
À retenir

- On crée un projet Quarkus 3.27 pour Java 17 avec le plugin Maven et `-DplatformVersion=3.27.6.1 -DjavaVersion=17`.
- `./mvnw quarkus:dev` : rechargement à chaud, Dev UI sur `/q/dev-ui/`, tests continus avec `r`.
- `@QuarkusTest` + RestAssured testent l'application par de vraies requêtes HTTP.
- `./mvnw package` produit `target/quarkus-app/quarkus-run.jar`, lancé avec `java -jar`.
</div>

# Une API REST qui parle JSON {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- exposer des données par des points d'accès REST (`GET`, `POST`, `PUT`, `DELETE`) ;
- échanger du JSON avec des records ;
- valider les données reçues et renvoyer les bons codes HTTP ;
- transformer les exceptions en réponses d'erreur lisibles.
</div>

<div class="box clair" markdown="1">
En clair

Une **API REST** est un guichet : chaque adresse (`/livres`, `/livres/9782253004226`) désigne une ressource, et le **verbe HTTP** dit ce qu'on veut en faire. `GET` pour lire, `POST` pour créer, `PUT` pour remplacer, `DELETE` pour supprimer. Les données voyagent en **JSON**, et le **code de statut** de la réponse (200, 404…) dit si tout s'est bien passé.
</div>

<figure>
<svg viewBox="0 0 640 170" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<rect x="10" y="40" width="120" height="70" rx="8" fill="#f4f5f7" stroke="#8a96a3" stroke-width="2"/><text x="70" y="70" text-anchor="middle" font-weight="bold">client</text><text x="70" y="88" text-anchor="middle" font-size="11">navigateur, appli…</text>
<rect x="250" y="25" width="170" height="100" rx="8" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="335" y="50" text-anchor="middle" font-weight="bold">LivreResource</text>
<text x="335" y="70" text-anchor="middle" font-size="11">@Path("/livres")</text><text x="335" y="86" text-anchor="middle" font-size="11">@GET @Path("/{isbn}")</text><text x="335" y="102" text-anchor="middle" font-size="11">trouver(isbn)</text>
<rect x="510" y="40" width="120" height="70" rx="8" fill="#f1faf3" stroke="#2e9b4f" stroke-width="2"/><text x="570" y="70" text-anchor="middle" font-weight="bold">catalogue</text><text x="570" y="88" text-anchor="middle" font-size="11">(mémoire, puis base)</text>
<g stroke="#555" stroke-width="2" fill="#555"><line x1="130" y1="58" x2="245" y2="58"/><polygon points="250,58 240,53 240,63"/><line x1="250" y1="95" x2="135" y2="95"/><polygon points="130,95 140,90 140,100"/>
<line x1="420" y1="75" x2="505" y2="75"/><polygon points="510,75 500,70 500,80"/></g>
<text x="190" y="50" text-anchor="middle" font-size="10.5">GET /livres/978…226</text>
<text x="190" y="115" text-anchor="middle" font-size="10.5">200 + {"titre": "Germinal", …}</text>
<text x="190" y="132" text-anchor="middle" font-size="10.5" fill="#b3341b">ou 404 + {"erreur": "…"}</text>
<text x="335" y="155" text-anchor="middle" font-size="11" fill="#555">Jackson convertit l'objet Java renvoyé en JSON</text>
</svg>
<figcaption>Figure 2.1 — Le trajet d'une requête : adresse et verbe → méthode Java → objet → JSON.</figcaption>
</figure>

## Les annotations REST

| Annotation / type | Rôle | Exemple |
|---|---|---|
| `@Path` | adresse de la ressource ou de la méthode | `@Path("/livres")`, `@Path("/{isbn}")` |
| `@GET` `@POST` `@PUT` `@DELETE` | verbe HTTP traité | `@POST` |
| `@PathParam` | lire un morceau de l'adresse | `@PathParam("isbn") String isbn` |
| `@QueryParam` | lire un paramètre `?cle=valeur` | `@QueryParam("genre") String genre` |
| `Response` | choisir soi-même le code et les en-têtes | `Response.created(uri).entity(dto).build()` |

| Code | Signification | Quand ? |
|---|---|---|
| 200 OK | succès avec un corps | lecture, modification |
| 201 Created | ressource créée | `POST` réussi |
| 204 No Content | succès sans corps | méthode `void`, typiquement `DELETE` |
| 400 Bad Request | données invalides | échec de validation |
| 404 Not Found | ressource introuvable | ISBN inconnu |
| 409 Conflict | règle métier violée | ISBN déjà utilisé, livre déjà emprunté |

## JSON avec des records

Une méthode qui renvoie un objet (ou une liste) produit du JSON ; un paramètre sans annotation reçoit le corps JSON de la requête. Les **records** sont parfaits pour cela. On y ajoute les contraintes de **Bean Validation** :

```java
public record LivreDto(
        @NotBlank @Pattern(regexp = "\\d{13}", message = "doit contenir 13 chiffres") String isbn,
        @NotBlank @Size(max = 200) String titre,
        @NotBlank String auteur,
        String genre,
        @Positive int annee) { }
```

| Contrainte | Vérifie que… |
|---|---|
| `@NotNull` / `@NotBlank` | la valeur est présente / le texte n'est pas vide |
| `@Size(max = …)` | la longueur est limitée |
| `@Pattern(regexp = …)` | le texte respecte un format |
| `@Positive`, `@Min`, `@Max` | le nombre est dans les bornes |
| `@Email` | le texte ressemble à une adresse email |

Il suffit d'annoter le paramètre avec `@Valid` : si une contrainte n'est pas respectée, Quarkus répond **400** tout seul, sans même appeler la méthode.

## Un catalogue en mémoire

En attendant la base de données (chapitre 4), le catalogue vit dans une `Map`, à l'intérieur d'un bean `@ApplicationScoped` : une seule instance, partagée par toutes les requêtes. Le chapitre 3 expliquera ce mécanisme en détail.

```java
/** Le catalogue, en mémoire pour l'instant (chapitre 2). La base de données arrive au chapitre 4. */
@ApplicationScoped
public class CatalogueEnMemoire {

    private final Map<String, LivreDto> livres = new ConcurrentHashMap<>();

    public List<LivreDto> tous() {
        return livres.values().stream().sorted(Comparator.comparing(LivreDto::titre)).toList();
    }

    public Optional<LivreDto> trouver(String isbn) {
        return Optional.ofNullable(livres.get(isbn));
    }

    public boolean existe(String isbn) {
        return livres.containsKey(isbn);
    }

    public void sauver(LivreDto livre) {
        livres.put(livre.isbn(), livre);
    }

    public boolean supprimer(String isbn) {
        return livres.remove(isbn) != null;
    }
}
```

## Les erreurs

Le code métier lance des exceptions qui ont un **sens** : `RessourceIntrouvableException`, `RegleMetierException`. Une classe dédiée les traduit en réponses HTTP :

```java
/** Transforme nos exceptions métier en réponses HTTP lisibles. */
public class TraducteurErreurs {

    @ServerExceptionMapper
    public Response introuvable(RessourceIntrouvableException e) {
        return Response.status(Response.Status.NOT_FOUND).entity(new Erreur(e.getMessage())).build();
    }

    @ServerExceptionMapper
    public Response regleViolee(RegleMetierException e) {
        return Response.status(Response.Status.CONFLICT).entity(new Erreur(e.getMessage())).build();
    }
}
```

`@ServerExceptionMapper` est la forme courte, propre à Quarkus REST, de l'`ExceptionMapper` standard de JAX-RS évoqué dans le livre *Core Java* : même rôle, moins de code. `Erreur` est un simple record `Erreur(String erreur)`.

<div class="box piege" markdown="1">
Piège : garder des données dans la ressource REST

Dans Quarkus REST, une classe de ressource est par défaut une instance **unique**, partagée par toutes les requêtes. Y stocker des données dans des champs mélange les responsabilités et ouvre la porte aux erreurs de concurrence. Rangez les données dans un bean dédié (`CatalogueEnMemoire`), et laissez à la ressource un seul rôle : traduire HTTP ↔ Java.
</div>

<div class="box clair" markdown="1">
Et dans Java EE ?

Le même code fonctionnerait presque tel quel sur WildFly : JAX-RS, Bean Validation et la sérialisation JSON sont des standards. Quarkus utilise Jackson au lieu de JSON-B, et ajoute ses raccourcis (`@ServerExceptionMapper`, injection par constructeur sans `@Inject`).
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Le catalogue des livres

1. Créez `LivreDto`, `CatalogueEnMemoire`, les deux exceptions, `Erreur` et `TraducteurErreurs`.
2. Écrivez `LivreResource` :

```java
@Path("/livres")
public class LivreResource {

    @Inject
    CatalogueEnMemoire catalogue;
```

```java
    @GET
    public List<LivreDto> lister() {
        return catalogue.tous();
    }
```

```java
@GET
@Path("/{isbn}")
public LivreDto trouver(@PathParam("isbn") String isbn) {
    return catalogue.trouver(isbn)
            .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
}

@POST
public Response creer(@Valid LivreDto livre) {
    if (catalogue.existe(livre.isbn())) {
        throw new RegleMetierException("un livre avec l'ISBN " + livre.isbn() + " existe déjà");
    }
    catalogue.sauver(livre);
    return Response.created(URI.create("/livres/" + livre.isbn())).entity(livre).build();
}

@DELETE
@Path("/{isbn}")
public void supprimer(@PathParam("isbn") String isbn) {
    if (!catalogue.supprimer(isbn)) {
        throw new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn);
    }
}
```

3. En mode dev, testez avec `curl` (sous PowerShell, tapez `curl.exe`) :

```bash
curl -i -X POST localhost:8080/livres -H "Content-Type: application/json" \
     -d '{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}'
curl -i localhost:8080/livres/9782253004226        # 200 et le livre
curl -i localhost:8080/livres/0000000000000        # 404 et {"erreur": ...}
```

4. Envoyez un livre avec `"isbn": "12"` : la réponse est un 400 qui décrit la contrainte violée.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Ajoutez `GET /livres/nombre`, qui renvoie `{"nombre": 3}`.
2. ★★ Ajoutez `PUT /livres/{isbn}`, qui remplace un livre existant (404 s'il n'existe pas, 409 si l'ISBN du corps diffère de celui de l'adresse).
3. ★★ Ajoutez à `GET /livres` un paramètre facultatif `?genre=roman` qui filtre la liste.
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★★ — Les membres en mémoire

Créez `/membres` : `GET` (liste), `GET /{id}` (404 si inconnu) et `POST`, qui inscrit un membre `{"nom": …, "email": …}`, lui attribue un numéro croissant et répond 201. Le nom est obligatoire et l'email doit être valide (sinon 400). Les données vivent dans un bean `RegistreMembres`, pas dans la ressource. Écrivez un test qui couvre les quatre cas (201, 200, 400, 404).
</div>

<div class="box retenir" markdown="1">
À retenir

- Adresse (`@Path`) + verbe (`@GET`…) → une méthode Java ; l'objet renvoyé devient du JSON.
- Les records font d'excellents objets d'échange ; `@Valid` + contraintes → 400 automatique.
- Chaque situation a son code : 201 à la création, 204 sans corps, 404 introuvable, 409 conflit.
- Les exceptions métier sont traduites en HTTP à un seul endroit (`@ServerExceptionMapper`).
</div>

# L'injection de dépendances avec CDI {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- déclarer des beans et choisir leur portée (`@ApplicationScoped`, `@Singleton`, `@RequestScoped`, `@Dependent`) ;
- injecter par champ ou par constructeur, y compris une interface ;
- fournir un objet qui n'est pas à nous avec un **producteur** (`@Produces`) ;
- publier et écouter des **événements**, agir au démarrage.
</div>

<div class="box clair" markdown="1">
En clair

CDI est le **service du personnel** de l'application : au lieu que chaque classe embauche elle-même ses collaborateurs avec `new`, elle déclare ce dont elle a besoin, et CDI le lui fournit. Dans Quarkus, ce service s'appelle **ArC**, et il fait tout son travail de recrutement **au build** : une dépendance introuvable ou ambiguë est une erreur de compilation, pas une surprise en production.
</div>

## Beans et portées

Une classe devient un **bean** dès qu'elle porte une annotation de portée. La portée dit **combien** d'instances existent et **combien de temps** elles vivent :

| Portée | Instances | À savoir |
|---|---|---|
| `@ApplicationScoped` | une pour toute l'application | créée au premier usage, via un **proxy** ; le choix recommandé par défaut |
| `@Singleton` | une pour toute l'application | pas de proxy, créée dès qu'on l'injecte |
| `@RequestScoped` | une par requête HTTP | détruite à la fin de la requête |
| `@Dependent` | une par point d'injection | vit aussi longtemps que l'objet qui la reçoit |

Le **proxy** est un intermédiaire que CDI injecte à la place du vrai objet : il crée l'instance au premier appel et transmet chaque appel. C'est ce qui permet d'injecter un bean de portée requête dans un bean de portée application.

## Injecter

<figure>
<svg viewBox="0 0 640 200" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<rect x="210" y="8" width="220" height="40" rx="6" fill="#f6f1fb" stroke="#7b4bb3" stroke-width="2"/><text x="320" y="33" text-anchor="middle" font-weight="bold">conteneur CDI (ArC)</text>
<rect x="20" y="80" width="170" height="44" rx="6" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="105" y="100" text-anchor="middle" font-weight="bold">SimulationResource</text><text x="105" y="116" text-anchor="middle" font-size="10.5">a besoin de…</text>
<rect x="250" y="80" width="170" height="44" rx="6" fill="#f1faf3" stroke="#2e9b4f" stroke-width="2"/><text x="335" y="100" text-anchor="middle" font-weight="bold">PolitiqueRetard</text><text x="335" y="116" text-anchor="middle" font-size="10.5">interface → PolitiqueStandard</text>
<rect x="450" y="80" width="170" height="44" rx="6" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="535" y="100" text-anchor="middle" font-weight="bold">Clock</text><text x="535" y="116" text-anchor="middle" font-size="10.5">fabriqué par @Produces</text>
<g stroke="#555" stroke-width="1.8" fill="#555"><line x1="190" y1="102" x2="245" y2="102"/><polygon points="250,102 240,97 240,107"/>
<path d="M105 124 Q105 170 300 170 Q520 170 530 128" fill="none"/><polygon points="530,124 525,134 535,134"/></g>
<g stroke="#7b4bb3" stroke-dasharray="4 3" stroke-width="1.5"><line x1="260" y1="48" x2="120" y2="80"/><line x1="320" y1="48" x2="335" y2="80"/><line x1="380" y1="48" x2="520" y2="80"/></g>
<text x="320" y="192" text-anchor="middle" font-size="11" fill="#555">CDI crée chaque objet et le passe à ceux qui en ont besoin</text>
</svg>
<figcaption>Figure 3.1 — Personne ne fait <code>new</code> : CDI assemble le graphe d'objets.</figcaption>
</figure>

Deux façons d'injecter :

```java
@Path("/accueil")
public class AccueilResource {
    @Inject
    Accueil accueil;                  // par champ : visibilité « package » plutôt que private
}

@Path("/simulation")
public class SimulationResource {
    private final PolitiqueRetard politique;
    private final Clock horloge;

    SimulationResource(PolitiqueRetard politique, Clock horloge) {   // par constructeur :
        this.politique = politique;                                  // @Inject facultatif s'il
        this.horloge = horloge;                                      // n'y a qu'un constructeur
    }
}
```

L'injection par constructeur est la plus claire : les dépendances sont visibles d'un coup d'œil, et les champs peuvent être `final`. Pour l'injection par champ, les guides Quarkus recommandent la visibilité « package » (pas de mot-clé) plutôt que `private`, ce qui évite la réflexion.

On peut injecter une **interface** : CDI cherche l'unique bean qui l'implémente.

```java
/** Un contrat : le service ne dépend que de cette interface, CDI lui fournit l'implémentation. */
public interface PolitiqueRetard {
    double penalite(long joursDeRetard);
}
```

```java
/** La seule implémentation de PolitiqueRetard : CDI l'injecte partout où l'interface est demandée. */
@ApplicationScoped
public class PolitiqueStandard implements PolitiqueRetard {

    @Override
    public double penalite(long joursDeRetard) {
        return joursDeRetard * 0.50;
    }
}
```

S'il n'y a **aucune** implémentation, ou s'il y en a **deux** sans moyen de choisir, le build échoue (*UnsatisfiedResolution* ou *AmbiguousResolution*). On choisit alors avec un **qualificateur**, par exemple `@Identifier("etudiant")` (exercice 2).

## Les producteurs

`Clock` est une classe du JDK : on ne peut pas l'annoter. Un **producteur** explique à CDI comment en fabriquer une :

```java
/**
 * Producteur CDI : Clock n'est pas une classe à nous, on dit donc à CDI comment en fabriquer une.
 * Partout où l'on écrit « @Inject Clock horloge », CDI appelle cette méthode.
 */
@ApplicationScoped
public class HorlogeProducteur {

    @Produces
    @ApplicationScoped
    Clock horloge() {
        return Clock.systemDefaultZone();
    }
}
```

L'intérêt devient visible dans les tests (chapitre 7) : une horloge de test, déclarée `@Alternative`, remplace celle-ci, et l'on peut « avancer le temps » de 25 jours pour tester les retards, sans toucher au code métier.

## Événements et démarrage

Un bean peut **publier** un événement sans savoir qui l'écoute. Le service d'emprunt (chapitre 7) annonce chaque emprunt :

```java
evenements.fire(new EmpruntEffectue(isbn, idMembre));   // evenements : un Event<EmpruntEffectue> injecté
```

et un autre bean l'écoute avec `@Observes` :

```java
@ApplicationScoped
public class JournalEmprunts {

    private final AtomicLong total = new AtomicLong();

    void surEmprunt(@Observes EmpruntEffectue evenement) {
        long n = total.incrementAndGet();
        Log.infof("Emprunt n° %d : livre %s, membre %d", n, evenement.isbn(), evenement.idMembre());
    }

    public long total() {
        return total.get();
    }
}
```

L'événement `StartupEvent`, publié par Quarkus lui-même, sert à exécuter du code au démarrage (exercice 3). `@PostConstruct` et `@PreDestroy` marquent des méthodes appelées juste après la création et juste avant la destruction d'un bean.

Enfin, Quarkus **supprime au build les beans que personne n'utilise**. Si un bean n'est utilisé que par une recherche dynamique, annotez-le `@Unremovable`.

<div class="box piege" markdown="1">
Piège : l'appel interne qui contourne CDI

`@Transactional` et les intercepteurs (mini-projet) agissent quand l'appel **passe par CDI**, c'est-à-dire quand il vient d'un autre bean. Un appel interne `this.methode()` va directement à l'objet : l'annotation est ignorée, sans aucun message. Si une méthode doit être transactionnelle, appelez-la depuis un autre bean.
</div>

<div class="box clair" markdown="1">
Et dans Java EE ?

C'est le même CDI : mêmes annotations, mêmes portées. La différence est le moment : un serveur Java EE résout les injections au démarrage, Quarkus au build. Quarkus implémente « CDI Lite » : quelques fonctions rares de CDI ne sont pas disponibles (par exemple `@ConversationScoped`), et `@SessionScoped` demande une extension dédiée.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Les briques du service d'emprunt

1. Créez l'interface `PolitiqueRetard`, son implémentation `PolitiqueStandard` et le producteur `HorlogeProducteur` ci-dessus.
2. Créez une ressource qui reçoit tout par son constructeur :

```java
@Path("/simulation")
public class SimulationResource {

    public record Simulation(LocalDate dateRetour, long joursDeRetard, double penalite) { }

    private final PolitiqueRetard politique;
    private final Clock horloge;

    SimulationResource(PolitiqueRetard politique, Clock horloge) {
        this.politique = politique;
        this.horloge = horloge;
    }

    @GET
    @Path("/{joursDeRetard}")
    public Simulation simuler(@PathParam("joursDeRetard") long joursDeRetard) {
        LocalDate dateRetour = LocalDate.now(horloge).plusDays(21);
        return new Simulation(dateRetour, joursDeRetard, politique.penalite(joursDeRetard));
    }
}
```

3. Appelez `GET /simulation/4`. *Réponse attendue :* `{"dateRetour": "<aujourd'hui + 21 jours>", "joursDeRetard": 4, "penalite": 2.0}`.
4. Ajoutez une seconde classe qui implémente `PolitiqueRetard`, sans rien d'autre : lisez l'erreur de build (*Ambiguous dependencies*), puis supprimez-la.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Réécrivez `AccueilResource` (mini-projet 1) avec une injection par constructeur.
2. ★★ Ajoutez une `PolitiqueEtudiant` (0,20 € par jour, plafonnée à 5 €) **sans** casser l'injection de `PolitiqueRetard` existante. Injectez-la ailleurs explicitement. *Indice :* `@Identifier("etudiant")`. *Sortie attendue pour 30 jours :* standard `15.0`, étudiant `5.0`.
3. ★★ Au démarrage, écrivez dans le journal « Bibliothèque ouverte : N livres au catalogue ». *Indice :* `@Observes StartupEvent`.
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★★ — Le chronomètre

Créez une annotation `@Chronometre` et un **intercepteur** qui mesure la durée de chaque méthode annotée et l'écrit dans le journal (« emprunter a pris 12 ms »). *Indices :* `@InterceptorBinding` sur l'annotation ; `@Interceptor`, `@Priority` et une méthode `@AroundInvoke` qui appelle `contexte.proceed()`. Appliquez-le à une méthode d'un bean, puis vérifiez qu'il ne s'applique pas lors d'un appel interne.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un bean = une classe avec une portée ; `@ApplicationScoped` par défaut.
- Injection par constructeur (claire, champs `final`) ou par champ (visibilité package).
- On injecte des interfaces ; zéro ou deux implémentations → erreur **au build**, qu'un qualificateur résout.
- `@Produces` fabrique ce qui n'est pas à nous ; `Event.fire` / `@Observes` découplent ; `StartupEvent` pour le démarrage.
- Les annotations de CDI ne s'appliquent pas aux appels internes `this.m()`.
</div>

# Dev Services : une base de données sans rien installer {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- ajouter l'accès aux données à un projet existant ;
- comprendre ce que font les Dev Services et quand ils se déclenchent ;
- séparer la configuration de dev, de test et de production avec les profils.
</div>

<div class="box clair" markdown="1">
En clair

Pour travailler avec PostgreSQL, il faudrait l'installer, créer une base, un utilisateur… Les **Dev Services** le font pour vous : en mode dev et en test, si vous n'avez configuré **aucune** adresse de base, Quarkus démarre lui-même un PostgreSQL dans un conteneur Docker, s'y connecte, puis l'arrête quand vous quittez.
</div>

## Ajouter les extensions

```bash
./mvnw quarkus:add-extension -Dextensions="hibernate-orm-panache,jdbc-postgresql"
```

La commande ajoute les deux dépendances au `pom.xml`, sans numéro de version (le BOM s'en charge). `./mvnw quarkus:list-extensions` liste toutes les extensions disponibles.

## Ce qui se passe au démarrage

<figure>
<svg viewBox="0 0 640 210" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<rect x="15" y="20" width="170" height="60" rx="8" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="100" y="45" text-anchor="middle" font-weight="bold">./mvnw quarkus:dev</text><text x="100" y="63" text-anchor="middle" font-size="11">ou ./mvnw test</text>
<rect x="235" y="20" width="180" height="60" rx="8" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="325" y="42" text-anchor="middle" font-weight="bold">jdbc-postgresql présent</text><text x="325" y="60" text-anchor="middle" font-size="11">mais aucune jdbc.url ?</text>
<rect x="465" y="20" width="160" height="60" rx="8" fill="#f1faf3" stroke="#2e9b4f" stroke-width="2"/><text x="545" y="42" text-anchor="middle" font-weight="bold">Docker</text><text x="545" y="60" text-anchor="middle" font-size="11">conteneur postgres:17</text>
<rect x="235" y="125" width="180" height="60" rx="8" fill="#f6f1fb" stroke="#7b4bb3" stroke-width="2"/><text x="325" y="148" text-anchor="middle" font-weight="bold">Quarkus se connecte</text><text x="325" y="166" text-anchor="middle" font-size="11">tables recréées (drop-and-create)</text>
<g stroke="#555" stroke-width="2" fill="#555"><line x1="185" y1="50" x2="230" y2="50"/><polygon points="235,50 225,45 225,55"/><line x1="415" y1="50" x2="460" y2="50"/><polygon points="465,50 455,45 455,55"/>
<path d="M545 80 Q545 155 420 155" fill="none"/><polygon points="415,155 425,150 425,160"/></g>
<text x="440" y="40" font-size="10" fill="#1f7a3b">oui</text>
<text x="545" y="105" font-size="10.5" fill="#555">adresse, utilisateur, mot de passe</text><text x="545" y="119" font-size="10.5" fill="#555">transmis automatiquement</text>
<text x="100" y="160" text-anchor="middle" font-size="10.5" fill="#b3341b">jamais en production :</text><text x="100" y="175" text-anchor="middle" font-size="10.5" fill="#b3341b">là, on configure la vraie base</text>
</svg>
<figcaption>Figure 4.1 — Les Dev Services se déclenchent tout seuls, en dev et en test uniquement.</figcaption>
</figure>

Au démarrage, le journal le confirme :

```text
Dev Services for default datasource (postgresql) started - container ID is 47ad4a78a27f
Setting quarkus.hibernate-orm.schema-management.strategy=drop-and-create to initialize Dev Services managed database
```

Pendant que le mode dev tourne, `docker ps` montre le conteneur `postgres:17`. Il disparaît quand on quitte Quarkus.

## La configuration et les profils

Une même clé peut avoir une valeur différente selon le **profil** : `%dev.` (mode dev), `%test.` (tests), `%prod.` (application lancée avec `java -jar`). Voici la configuration complète du projet fil rouge :

```properties
# --- Base de données ---------------------------------------------------------
# En dev et en test : rien à configurer, Dev Services démarre PostgreSQL dans Docker.
quarkus.datasource.db-kind=postgresql

# En production (profil prod) : la vraie base.
%prod.quarkus.datasource.username=bibliotheque
%prod.quarkus.datasource.password=bibliotheque
%prod.quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/bibliotheque
# Pour ce livre seulement : en vrai projet, préférez des migrations (Flyway).
%prod.quarkus.hibernate-orm.schema-management.strategy=update

# --- Hibernate ORM -------------------------------------------------------------
# Afficher le SQL envoyé à la base, en dev uniquement.
%dev.quarkus.hibernate-orm.log.sql=true
# Données de démonstration chargées au démarrage (dev et test).
quarkus.hibernate-orm.sql-load-script=import.sql
%prod.quarkus.hibernate-orm.sql-load-script=no-file

# --- Tests ---------------------------------------------------------------------
# Port aléatoire pour les tests : évite le conflit si le port 8081 est déjà pris.
quarkus.http.test-port=0
```

La règle à retenir : **dès qu'une adresse de base (`jdbc.url`) est configurée pour un profil, les Dev Services s'éteignent pour ce profil**. C'est pourquoi l'adresse réelle est préfixée par `%prod.`.

| Propriété | Rôle |
|---|---|
| `quarkus.datasource.db-kind` | le type de base (`postgresql`, `mysql`…) |
| `quarkus.datasource.jdbc.url`, `username`, `password` | la connexion à une vraie base (éteint les Dev Services) |
| `quarkus.datasource.devservices.image-name` | l'image Docker à utiliser (par défaut `postgres:17` en Quarkus 3.27) |
| `quarkus.datasource.devservices.enabled` | activer ou non les Dev Services pour cette base |
| `quarkus.devservices.enabled` | interrupteur général de tous les Dev Services |

<div class="box piege" markdown="1">
Piège : Docker n'est pas démarré

Si Docker Desktop est arrêté, Quarkus ne peut pas créer le conteneur et le démarrage échoue avec un message sur l'environnement Docker introuvable. Lancez Docker Desktop, puis relancez. Le premier démarrage télécharge l'image PostgreSQL : il est plus long, mais seulement la première fois.
</div>

<div class="box clair" markdown="1">
Et dans Java EE ?

Dans le livre *Java EE*, il fallait démarrer PostgreSQL avec Docker Compose, installer le pilote JDBC comme module de WildFly et déclarer la source de données avec `jboss-cli`. Avec Quarkus, une extension et une ligne de configuration suffisent en développement.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Brancher la base

1. Ajoutez les extensions `hibernate-orm-panache` et `jdbc-postgresql` avec la commande ci-dessus.
2. Dans `application.properties`, ajoutez `quarkus.datasource.db-kind=postgresql` et les trois lignes `%prod.` de connexion.
3. Lancez `./mvnw quarkus:dev` et repérez dans le journal la ligne « Dev Services for default datasource ».
4. Dans un autre terminal, tapez `docker ps` : notez l'image et le port du conteneur.
5. Ouvrez la Dev UI et trouvez la carte de la source de données (*Datasources* ou *Dev Services*).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quittez le mode dev (`q`) et relancez `docker ps`. Qu'est devenu le conteneur ?
2. ★★ Imposez l'image `postgres:16` avec la propriété adéquate et vérifiez avec `docker ps`.
3. ★★ Ajoutez `quarkus.devservices.enabled=false` et relancez le mode dev. Lisez l'erreur : que manque-t-il à Quarkus ? Retirez la ligne.
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Votre propre base de développement

Certaines équipes préfèrent une base qui survit aux redémarrages. Lancez vous-même un PostgreSQL :

```bash
docker run -d --name bibliotheque-db -e POSTGRES_USER=bibliotheque -e POSTGRES_PASSWORD=bibliotheque -e POSTGRES_DB=bibliotheque -p 5432:5432 postgres:17
```

Configurez le profil `%dev.` pour qu'il s'y connecte (adresse, utilisateur, mot de passe). Vérifiez dans le journal que les Dev Services ne démarrent plus, et que les données créées restent là après un redémarrage. Pensez à `schema-management.strategy` (chapitre 5).
</div>

<div class="box retenir" markdown="1">
À retenir

- Extension JDBC présente + aucune `jdbc.url` → Quarkus démarre la base dans Docker (dev et test seulement).
- Les profils `%dev.`, `%test.`, `%prod.` séparent les configurations ; configurer une adresse éteint les Dev Services.
- `./mvnw quarkus:add-extension -Dextensions=...` ajoute des extensions sans se soucier des versions.
- Docker doit être démarré.
</div>

# Hibernate ORM : des objets dans des tables {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- déclarer des entités JPA et leurs relations ;
- choisir la stratégie de gestion du schéma ;
- charger des données de démonstration ;
- lire et écrire avec l'`EntityManager`, dans une transaction.
</div>

<div class="box clair" markdown="1">
En clair

**Hibernate ORM** fait le pont entre vos objets Java et les tables de la base : une classe `@Entity` correspond à une table, chacun de ses champs à une colonne, et un objet à une ligne. Vous manipulez des objets, Hibernate écrit le SQL.
</div>

## Des entités

<figure>
<svg viewBox="0 0 640 190" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="11.5">
<g fill="#fff" stroke="#0f3a5f" stroke-width="2"><rect x="15" y="20" width="175" height="150" rx="6"/><rect x="232" y="20" width="175" height="150" rx="6"/><rect x="450" y="20" width="175" height="110" rx="6"/></g>
<g fill="#e6eef6"><rect x="16" y="21" width="173" height="26"/><rect x="233" y="21" width="173" height="26"/><rect x="451" y="21" width="173" height="26"/></g>
<g font-weight="bold" text-anchor="middle"><text x="102" y="39">livre</text><text x="320" y="39">emprunt</text><text x="537" y="39">membre</text></g>
<g font-family="Consolas, monospace" font-size="11"><text x="25" y="66">🔑 id</text><text x="25" y="84">isbn (unique)</text><text x="25" y="102">titre</text><text x="25" y="120">auteur</text><text x="25" y="138">genre</text><text x="25" y="156">annee</text>
<text x="242" y="66">🔑 id</text><text x="242" y="84">livre_id  →</text><text x="242" y="102">membre_id →</text><text x="242" y="120">debut</text><text x="242" y="138">finPrevue</text><text x="242" y="156">retour</text>
<text x="460" y="66">🔑 id</text><text x="460" y="84">nom</text><text x="460" y="102">email</text></g>
<g stroke="#c26a00" stroke-width="2" fill="none"><path d="M233 80 L190 66"/><path d="M406 98 L450 66"/></g>
<text x="215" y="180" font-size="10.5" fill="#555" text-anchor="middle">plusieurs emprunts → un livre</text><text x="537" y="150" font-size="10.5" fill="#555" text-anchor="middle">plusieurs emprunts → un membre</text>
</svg>
<figcaption>Figure 5.1 — Les tables générées par Hibernate à partir des entités (@ManyToOne = clé étrangère).</figcaption>
</figure>

Une entité « classique » : un identifiant, des champs privés, un constructeur sans argument (exigé par JPA) :

```java
/**
 * Un membre, en style « Repository » : une entité JPA classique, qui ne sait rien de la base.
 * C'est MembreRepository qui la lit et l'enregistre.
 */
@Entity
public class Membre {

    @Id
    @GeneratedValue
    private Long id;

    private String nom;

    private String email;

    protected Membre() { }          // exigé par JPA

    public Membre(String nom, String email) {
        this.nom = nom;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
}
```

Une relation « plusieurs emprunts pour un livre » s'écrit `@ManyToOne` : Hibernate crée la clé étrangère `livre_id`.

```java
@Entity
@Table(name = "emprunt")
public class Emprunt {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(optional = false)          // plusieurs emprunts pour un même livre
    private Livre livre;

    @ManyToOne(optional = false)          // plusieurs emprunts pour un même membre
    private Membre membre;

    private LocalDate debut;
    private LocalDate finPrevue;
    private LocalDate retour;             // null tant que le livre n'est pas rendu
```

Il n'y a **pas de `persistence.xml`** à écrire : Quarkus trouve les entités tout seul et lit la configuration dans `application.properties`.

## Gérer le schéma

La propriété `quarkus.hibernate-orm.schema-management.strategy` dit ce qu'Hibernate fait des tables au démarrage :

| Valeur | Effet | Usage |
|---|---|---|
| `none` | ne touche à rien (**valeur par défaut**) | production avec un outil de migration |
| `create` | crée les tables manquantes | essais |
| `drop-and-create` | supprime puis recrée tout à chaque démarrage | développement (choisi automatiquement avec les Dev Services) |
| `drop` | supprime les tables | rarement |
| `update` | ajoute ce qui manque, sans rien supprimer | dépannage ; déconseillé en production |
| `validate` | vérifie que les tables correspondent aux entités | production |

En vrai projet, la production utilise `none` ou `validate`, et un outil de **migration** comme Flyway (vu dans le livre *Java EE*) fait évoluer le schéma. Ce livre se contente de `update` pour le TP de production du chapitre 7.

## Des données de démonstration

En Quarkus 3.27, un fichier `src/main/resources/import.sql` est exécuté après la création des tables, en dev et en test :

```sql
-- Données de démonstration (dev et test uniquement)
INSERT INTO Livre (id, isbn, titre, auteur, genre, annee) VALUES (1, '9782070360024', 'L''Étranger', 'Albert Camus', 'roman', 1942);
INSERT INTO Livre (id, isbn, titre, auteur, genre, annee) VALUES (2, '9782253004226', 'Germinal', 'Émile Zola', 'roman', 1885);
INSERT INTO Livre (id, isbn, titre, auteur, genre, annee) VALUES (3, '9782070408504', 'Candide', 'Voltaire', 'conte', 1759);
ALTER SEQUENCE Livre_SEQ RESTART WITH 100;

INSERT INTO Membre (id, nom, email) VALUES (1, 'Awa Koné', 'awa@exemple.fr');
INSERT INTO Membre (id, nom, email) VALUES (2, 'Koffi Yao', 'koffi@exemple.fr');
ALTER SEQUENCE Membre_SEQ RESTART WITH 100;
```

Les `ALTER SEQUENCE` repoussent le compteur d'identifiants au-delà des valeurs insérées à la main, pour que les prochains `persist` ne réutilisent pas `1`, `2` ou `3`. (Quarkus 4 remplace `import.sql` par `data.sql` : voir l'annexe C.)

## Lire et écrire

L'**EntityManager** est l'outil standard de JPA. Quarkus l'injecte comme n'importe quel bean :

```java
@Inject
EntityManager em;

Livre l = em.find(Livre.class, 1L);                       // par identifiant
List<Livre> romans = em.createQuery(
        "select l from Livre l where l.genre = :g", Livre.class)
        .setParameter("g", "roman").getResultList();      // JPQL : classes, pas tables
em.persist(nouveauLivre);                                  // INSERT (dans une transaction)
```

Toute **écriture** doit avoir lieu dans une transaction : annotez la méthode `@Transactional`. À la fin de la méthode, Hibernate envoie les modifications à la base ; si une `RuntimeException` sort de la méthode, tout est annulé. Un objet lu dans la transaction est **suivi** : modifier ses champs suffit, sans appeler `persist`. C'est ce que fait `rendre()` au chapitre 7.

Pour voir le SQL envoyé, la configuration active `%dev.quarkus.hibernate-orm.log.sql=true`.

<div class="box piege" markdown="1">
Piège : renvoyer les entités directement en JSON

Une entité avec des relations (`Emprunt` → `Livre` → …) peut produire un JSON énorme, ou une erreur si une relation n'est pas chargée. Convertissez les entités en **records DTO** (`EmpruntDto.depuis(e)`) avant de les renvoyer : vous choisissez exactement ce qui sort.
</div>

<div class="box clair" markdown="1">
Et dans Java EE ?

Les annotations JPA sont identiques (`jakarta.persistence` au lieu de `javax.persistence`), et l'`EntityManager` aussi. Disparaissent : le `persistence.xml`, la source de données déclarée dans le serveur et son nom JNDI.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Les entités de la bibliothèque

1. Créez les entités `Membre` et `Emprunt` ci-dessus (l'entité `Livre` arrive au chapitre 6, avec Panache).
2. Ajoutez `import.sql`, avec les deux membres de démonstration.
3. Lancez le mode dev avec `log.sql=true` : lisez les `create table` et la clé étrangère `livre_id` dans le journal.
4. Ajoutez un champ à `Membre`, enregistrez et appelez un point d'accès : la table est recréée avec la nouvelle colonne (`drop-and-create`).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Ajoutez une ligne à `import.sql` pour un troisième membre, sans casser la séquence.
2. ★★ Écrivez `GET /statistiques/genres`, qui renvoie `{"conte": 1, "roman": 2}` grâce à une requête JPQL `select l.genre, count(l) from Livre l group by l.genre` (à faire après le chapitre 6, quand `Livre` existe).
3. ★★ Que se passe-t-il si l'on appelle `em.persist(...)` dans une méthode **sans** `@Transactional` ? Essayez, puis expliquez le message.
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★★ — Les avis des lecteurs

Créez une entité `Avis` (note de 1 à 5, commentaire facultatif) liée à un livre par `@ManyToOne`, et une ressource `/avis/{isbn}` : `POST` pour donner un avis (400 si la note sort de 1 à 5, 404 si l'ISBN est inconnu), `GET` pour les lister, `GET /moyenne` pour la note moyenne. *Résultat attendu après deux avis de 5 et 3 :* `{"moyenne": 4.0}`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une `@Entity` = une table ; `@ManyToOne` = une clé étrangère ; pas de `persistence.xml`.
- `schema-management.strategy` : `drop-and-create` en dev (automatique), `none`/`validate` + migrations en production.
- `import.sql` charge des données de démonstration en dev et en test.
- Écriture = `@Transactional` ; un objet lu dans la transaction est suivi et enregistré tout seul.
- On renvoie des DTO, pas des entités.
</div>

# Panache : Active Record ou Repository {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer les patrons **Active Record** et **Repository** ;
- écrire une entité Panache et des requêtes simplifiées ;
- écrire un dépôt `PanacheRepository<T>` ;
- trier et paginer.
</div>

<div class="box clair" markdown="1">
En clair

**Panache** supprime le code répétitif d'Hibernate : `persist`, `findById`, `listAll`, `count`, `delete`… sont fournis. Il propose deux façons de ranger ce code, qui correspondent à deux patrons décrits par Martin Fowler : soit l'entité sait se lire et s'enregistrer elle-même (**Active Record**), soit un objet à part, le **dépôt**, s'en charge (**Repository**).
</div>

<figure>
<svg viewBox="0 0 640 185" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<text x="160" y="18" text-anchor="middle" font-weight="bold">Active Record</text><text x="480" y="18" text-anchor="middle" font-weight="bold">Repository</text>
<rect x="45" y="32" width="230" height="110" rx="8" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/>
<text x="160" y="54" text-anchor="middle" font-weight="bold">Livre extends PanacheEntity</text>
<g font-family="Consolas, monospace" font-size="11"><text x="60" y="78">public String titre; …</text><text x="60" y="98">Livre.listAll()</text><text x="60" y="116">Livre.parIsbn(isbn)</text><text x="60" y="134">livre.persist()</text></g>
<rect x="355" y="32" width="120" height="80" rx="8" fill="#fff" stroke="#0f3a5f" stroke-width="2"/><text x="415" y="54" text-anchor="middle" font-weight="bold">Membre</text><text x="415" y="74" text-anchor="middle" font-size="11">données</text><text x="415" y="90" text-anchor="middle" font-size="11">seulement</text>
<rect x="500" y="32" width="130" height="110" rx="8" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="565" y="54" text-anchor="middle" font-weight="bold">MembreRepository</text>
<g font-family="Consolas, monospace" font-size="10.5"><text x="508" y="78">listAll()</text><text x="508" y="98">findById(id)</text><text x="508" y="116">parEmail(…)</text><text x="508" y="134">persist(m)</text></g>
<g stroke="#555" stroke-width="1.8" fill="#555"><line x1="500" y1="72" x2="480" y2="72"/><polygon points="475,72 485,67 485,77"/></g>
<text x="160" y="168" text-anchor="middle" font-size="11" fill="#555">un objet = une ligne + son propre accès à la base</text>
<text x="490" y="168" text-anchor="middle" font-size="11" fill="#555">accès à la base séparé, « comme une collection »</text>
</svg>
<figcaption>Figure 6.1 — Les deux patrons, tels que Panache les propose.</figcaption>
</figure>

## Active Record : l'entité qui se gère elle-même

Martin Fowler décrit l'**Active Record** comme un objet qui représente une ligne d'une table, porte la logique liée à ces données **et** s'occupe lui-même de son accès à la base. Avec Panache, on hérite de `PanacheEntity`, qui fournit l'identifiant `id`, et on déclare les colonnes en champs **publics** :

```java
/**
 * Un livre du catalogue, en style « Active Record » :
 * l'entité porte ses données ET sait se lire / s'enregistrer elle-même.
 */
@Entity
public class Livre extends PanacheEntity {      // fournit l'identifiant « id »

    @Column(unique = true, nullable = false)
    public String isbn;

    @Column(nullable = false)
    public String titre;

    @Column(nullable = false)
    public String auteur;

    public String genre;

    public int annee;

    public static Optional<Livre> parIsbn(String isbn) {
        return find("isbn", isbn).firstResultOptional();
    }

    public static List<Livre> parAuteur(String auteur) {
        return list("auteur", auteur);
    }
}
```

Ces champs publics ne sont publics qu'en apparence : Quarkus génère des accesseurs et réécrit chaque `livre.titre` en appel d'accesseur. Les méthodes héritées s'appellent directement sur la classe :

| Méthode | Effet |
|---|---|
| `Livre.listAll()` / `Livre.count()` | toutes les lignes / leur nombre |
| `Livre.findById(id)` / `findByIdOptional(id)` | une ligne par identifiant |
| `Livre.find("isbn", isbn).firstResultOptional()` | requête simplifiée, premier résultat |
| `Livre.list("auteur", auteur)` | requête simplifiée, liste |
| `Livre.list("genre", Sort.by("annee"), genre)` | idem, triée |
| `Livre.count("auteur", a)` / `Livre.delete("genre", g)` | compter / supprimer selon un critère |
| `livre.persist()` / `livre.delete()` | enregistrer / supprimer cet objet |

Les **requêtes simplifiées** sont du HQL abrégé : `"isbn"` signifie `where isbn = ?1`, et l'on peut écrire une condition complète comme `"membre.id = ?1 and retour is null"`. La ressource des livres, réécrite sur la base, devient :

```java
@POST
@Transactional
public Response creer(@Valid LivreDto dto) {
    if (Livre.parIsbn(dto.isbn()).isPresent()) {
        throw new RegleMetierException("un livre avec l'ISBN " + dto.isbn() + " existe déjà");
    }
    Livre livre = new Livre();
    dto.copierDans(livre);
    livre.persist();
    return Response.created(URI.create("/livres/" + livre.isbn)).entity(LivreDto.depuis(livre)).build();
}
```

## Repository : un dépôt à part

Le **Repository**, toujours selon Fowler, est un intermédiaire entre le domaine et la base, qui offre une interface « comme une collection » et cache les détails des requêtes. Avec Panache, l'entité reste une entité JPA classique (`Membre`, chapitre 5) et un bean implémente `PanacheRepository<Membre>` :

```java
/** Toutes les méthodes classiques (persist, findById, listAll, count...) viennent de PanacheRepository. */
@ApplicationScoped
public class MembreRepository implements PanacheRepository<Membre> {

    public Optional<Membre> parEmail(String email) {
        return find("email", email).firstResultOptional();
    }
}
```

Toutes les méthodes du tableau précédent existent sur le dépôt, mais en méthodes d'instance : `membres.listAll()`, `membres.persist(m)`, `membres.findByIdOptional(id)`. On injecte le dépôt là où on en a besoin. C'est, en version complète, le dépôt générique que vous avez écrit vous-même dans le mini-projet du chapitre sur les génériques du livre *Core Java*.

| | Active Record | Repository |
|---|---|---|
| Où est l'accès aux données ? | dans l'entité (méthodes statiques) | dans un bean séparé |
| Code à écrire | le moins possible | un peu plus |
| Tester sans base | plus difficile (méthodes statiques) | facile (on remplace le dépôt) |
| Convient à | entités simples, CRUD | logique métier riche, grandes équipes |

<div class="box piege" markdown="1">
Pourquoi ce livre mélange les deux

Le projet fil rouge utilise **Active Record** pour `Livre` et **Repository** pour `Membre` et `Emprunt`, uniquement pour vous montrer les deux. Dans un vrai projet, choisissez **un** patron et tenez-vous-y.
</div>

## Trier et paginer

```java
PanacheQuery<Livre> requete = Livre.findAll(Sort.by("titre"));
List<Livre> page = requete.page(Page.of(0, 10)).list();    // page 0, 10 livres par page
int nombreDePages = requete.pageCount();
```

<div class="box clair" markdown="1">
Et dans Java EE ?

Java EE n'a pas d'équivalent standard : on écrit les requêtes avec l'`EntityManager`, ou l'on ajoute une bibliothèque. Panache reste construit **sur** Hibernate et JPA : rien ne vous empêche d'utiliser l'`EntityManager` quand une requête devient complexe (`getEntityManager()` dans un dépôt).
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Le catalogue passe en base

1. Créez l'entité `Livre` (Active Record) ci-dessus, et ajoutez les trois livres de démonstration à `import.sql`.
2. Réécrivez `LivreResource` sur la base : remplacez `CatalogueEnMemoire` par les méthodes de `Livre`, ajoutez `@Transactional` sur `POST`, `PUT` et `DELETE`. Le record `LivreDto` gagne deux méthodes, `depuis(Livre)` et `copierDans(Livre)`.
3. Créez `MembreRepository` et réécrivez `MembreResource` en injectant le dépôt par constructeur.
4. Testez avec `curl` : `GET /livres` renvoie les trois livres de `import.sql`, et un `POST` de Germinal répond maintenant 409, puisqu'il est déjà en base.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Ajoutez `Livre.parGenre(String genre)`, triée par année de parution. *Résultat attendu :* un roman de 1990 avant un roman de 2010.
2. ★ Comptez les livres d'un auteur en une ligne. *Résultat attendu pour Voltaire :* `1`.
3. ★★ Ajoutez à `MembreRepository` une méthode `rechercher(String debut)` qui trouve les membres dont le nom commence par `debut`, sans tenir compte des majuscules. *Résultat attendu pour « aw » :* Awa Koné.
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★★ — Le catalogue page par page

Créez `GET /catalogue?numero=0&taille=10`, qui renvoie `{"numero": 0, "pages": 3, "total": 25, "livres": [...]}` : les livres triés par titre, page par page. Les deux paramètres ont des valeurs par défaut (`@DefaultValue`).
</div>

<div class="box retenir" markdown="1">
À retenir

- Active Record (`extends PanacheEntity`, méthodes statiques) : l'entité gère son accès à la base.
- Repository (`implements PanacheRepository<T>`, bean injecté) : l'accès est séparé de l'entité.
- Requêtes simplifiées : `"isbn"`, `"auteur = ?1"`, `Sort.by(...)`, `page(Page.of(...))`.
- Dans un vrai projet, on choisit un seul des deux patrons.
</div>

# Projet final : l'API de la bibliothèque {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- assembler toutes les notions dans le service d'emprunt et sa ressource ;
- tester l'API de bout en bout, y compris le passage du temps ;
- lancer l'application en production avec une vraie base PostgreSQL.
</div>

<div class="box clair" markdown="1">
En clair

Toutes les pièces sont prêtes : les entités, les dépôts, la politique de retard, l'horloge, les événements. Il reste à écrire les **règles** de la bibliothèque dans un service, à les exposer, à les **prouver** par des tests, puis à faire tourner l'ensemble comme en production.
</div>

<figure>
<svg viewBox="0 0 640 220" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<g text-anchor="middle">
<rect x="20" y="15" width="600" height="38" rx="6" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="320" y="39"><tspan font-weight="bold">Ressources REST</tspan> · LivreResource · MembreResource · EmpruntResource · TraducteurErreurs</text>
<rect x="20" y="75" width="600" height="38" rx="6" fill="#f1faf3" stroke="#2e9b4f" stroke-width="2"/><text x="320" y="99"><tspan font-weight="bold">Service</tspan> · ServiceEmprunt (@Transactional) · PolitiqueRetard · Clock · Event&lt;EmpruntEffectue&gt;</text>
<rect x="20" y="135" width="600" height="38" rx="6" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="320" y="159"><tspan font-weight="bold">Accès aux données</tspan> · Livre (Active Record) · MembreRepository · EmpruntRepository</text>
<rect x="220" y="190" width="200" height="26" rx="6" fill="#f4f5f7" stroke="#8a96a3" stroke-width="2"/><text x="320" y="208">PostgreSQL</text></g>
<g stroke="#555" stroke-width="1.8" fill="#555"><line x1="320" y1="53" x2="320" y2="71"/><polygon points="320,75 315,66 325,66"/><line x1="320" y1="113" x2="320" y2="131"/><polygon points="320,135 315,126 325,126"/><line x1="320" y1="173" x2="320" y2="186"/><polygon points="320,190 315,181 325,181"/></g>
</svg>
<figcaption>Figure 7.1 — Les trois couches de l'API : chaque couche ne parle qu'à celle du dessous.</figcaption>
</figure>

## Le service d'emprunt

Toutes ses dépendances arrivent par le constructeur. Les règles : un livre ne peut pas être emprunté deux fois, un membre a au plus 3 emprunts en cours, un emprunt dure 21 jours.

```java
@ApplicationScoped
public class ServiceEmprunt {

    public static final int DUREE_JOURS = 21;
    public static final int MAX_EMPRUNTS = 3;

    private final EmpruntRepository emprunts;
    private final MembreRepository membres;
    private final PolitiqueRetard politique;
    private final Clock horloge;
    private final Event<EmpruntEffectue> evenements;

    ServiceEmprunt(EmpruntRepository emprunts, MembreRepository membres,
                   PolitiqueRetard politique, Clock horloge, Event<EmpruntEffectue> evenements) {
        this.emprunts = emprunts;
        this.membres = membres;
        this.politique = politique;
        this.horloge = horloge;
        this.evenements = evenements;
    }

    @Transactional
    public Emprunt emprunter(String isbn, Long idMembre) {
        Livre livre = Livre.parIsbn(isbn)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
        Membre membre = membres.findByIdOptional(idMembre)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun membre n° " + idMembre));
        if (emprunts.livreEmprunte(livre.id)) {
            throw new RegleMetierException(livre.titre + " est déjà emprunté");
        }
        if (emprunts.enCoursPourMembre(idMembre) >= MAX_EMPRUNTS) {
            throw new RegleMetierException("limite de " + MAX_EMPRUNTS + " emprunts atteinte");
        }
        Emprunt emprunt = new Emprunt(livre, membre, aujourdhui(), DUREE_JOURS);
        emprunts.persist(emprunt);
        evenements.fire(new EmpruntEffectue(isbn, idMembre));
        return emprunt;
    }

    @Transactional
    public Emprunt rendre(Long idEmprunt) {
        Emprunt emprunt = emprunts.findByIdOptional(idEmprunt)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun emprunt n° " + idEmprunt));
        if (!emprunt.enCours()) {
            throw new RegleMetierException("l'emprunt n° " + idEmprunt + " est déjà rendu");
        }
        emprunt.rendre(aujourdhui());     // pas de persist : l'entité est suivie par Hibernate
        return emprunt;
    }
```

Les requêtes du dépôt des emprunts utilisent la syntaxe simplifiée de Panache :

```java
@ApplicationScoped
public class EmpruntRepository implements PanacheRepository<Emprunt> {

    public boolean livreEmprunte(Long idLivre) {
        return count("livre.id = ?1 and retour is null", idLivre) > 0;
    }

    public long enCoursPourMembre(Long idMembre) {
        return count("membre.id = ?1 and retour is null", idMembre);
    }

    public List<Emprunt> duMembre(Long idMembre) {
        return list("membre.id", idMembre);
    }

    public List<Emprunt> enRetard(LocalDate aujourdhui) {
        return list("retour is null and finPrevue < ?1", Sort.by("finPrevue"), aujourdhui);
    }
}
```

## La ressource des emprunts

```java
@Path("/emprunts")
public class EmpruntResource {

    private final ServiceEmprunt service;

    EmpruntResource(ServiceEmprunt service) {
        this.service = service;
    }

    @POST
    public Response emprunter(@Valid DemandeEmprunt demande) {
        Emprunt e = service.emprunter(demande.isbn(), demande.idMembre());
        return Response.status(Response.Status.CREATED).entity(EmpruntDto.depuis(e)).build();
    }

    @POST
    @Path("/{id}/retour")
    public EmpruntDto rendre(@PathParam("id") Long id) {
        return EmpruntDto.depuis(service.rendre(id));
    }

    @GET
    @Path("/en-retard")
    public List<EmpruntDto> enRetard() {
        return service.enRetard().stream().map(EmpruntDto::depuis).toList();
    }

    @GET
    @Path("/penalites/{idMembre}")
    public Map<String, Object> penalites(@PathParam("idMembre") Long idMembre) {
        return Map.of("idMembre", idMembre, "montant", service.penalites(idMembre));
    }
}
```

`POST /emprunts` ne porte pas `@Transactional` : la transaction est ouverte par le service, qui est un autre bean. C'est exactement le cas où l'annotation fonctionne (voir le piège du chapitre 3).

## Les tests

Les tests créent leurs propres données par l'API, pour ne pas dépendre les uns des autres :

```java
@Test
void emprunterUnLivreDisponible() {
    String isbn = nouveauLivre("1000000000001", "Livre A");
    emprunter(isbn, 1)
        .statusCode(201)
        .body("titre", equalTo("Livre A"))
        .body("debut", equalTo(LocalDate.now().toString()))
        .body("finPrevue", equalTo(LocalDate.now().plusDays(21).toString()))
        .body("retour", nullValue());
}

@Test
void unLivreDejaEmprunteDonne409() {
    String isbn = nouveauLivre("1000000000002", "Livre B");
    emprunter(isbn, 1).statusCode(201);
    emprunter(isbn, 2)
        .statusCode(409)
        .body("erreur", equalTo("Livre B est déjà emprunté"));
}
```

Pour tester les **retards**, il faut faire passer le temps. Le producteur d'horloge du chapitre 3 rend cela possible : une horloge de test, déclarée `@Alternative` avec une `@Priority`, remplace l'horloge réelle dans toute l'application, pendant les tests seulement.

```java
@Alternative
@Priority(1)
@Singleton
public class HorlogeDeTest extends Clock {

    private final Clock reelle = Clock.systemDefaultZone();
    private volatile Duration decalage = Duration.ZERO;

    public void avancerDe(int jours) {
        decalage = decalage.plusDays(jours);
    }

    public void remettreAZero() {
        decalage = Duration.ZERO;
    }

    @Override
    public Instant instant() {
        return reelle.instant().plus(decalage);
    }

    @Override
    public ZoneId getZone() {
        return reelle.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        throw new UnsupportedOperationException();
    }
}
```

```java
@QuarkusTest
class RetardTest {

    @Inject
    HorlogeDeTest horloge;

    @AfterEach
    void remettreLHorlogeALHeure() {
        horloge.remettreAZero();
    }

    @Test
    void unEmpruntGardeTropLongtempsEstEnRetardEtPenalise() {
        given().contentType(ContentType.JSON)
               .body("{\"isbn\": \"3000000000001\", \"titre\": \"Livre oublié\", \"auteur\": \"X\", \"annee\": 2001}")
          .when().post("/livres").then().statusCode(201);
        long membre = given().contentType(ContentType.JSON)
               .body("{\"nom\": \"Distrait\", \"email\": \"distrait@exemple.fr\"}")
          .when().post("/membres").then().statusCode(201)
          .extract().jsonPath().getLong("id");
        given().contentType(ContentType.JSON)
               .body("{\"isbn\": \"3000000000001\", \"idMembre\": " + membre + "}")
          .when().post("/emprunts").then().statusCode(201);

        horloge.avancerDe(25);                 // 25 jours plus tard : 4 jours de retard

        given().when().get("/emprunts/en-retard")
          .then().statusCode(200).body("titre", hasItem("Livre oublié"));
        given().when().get("/emprunts/penalites/" + membre)
          .then().statusCode(200).body("montant", equalTo(2.0f));
    }
}
```

`./mvnw test` démarre PostgreSQL (Dev Services), puis exécute les 16 tests du projet. *Sortie attendue :* `Tests run: 16, Failures: 0, Errors: 0`.

## En production

1. Démarrez une vraie base (dans la vraie vie, elle est déjà là) :

```bash
docker run -d --name bibliotheque-db -e POSTGRES_USER=bibliotheque -e POSTGRES_PASSWORD=bibliotheque -e POSTGRES_DB=bibliotheque -p 5432:5432 postgres:17
```

2. Construisez, puis lancez avec le profil `prod`, activé automatiquement par `java -jar` :

```bash
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

3. Le journal affiche `Profile prod activated` ; les Dev Services ne démarrent pas, puisque `%prod.quarkus.datasource.jdbc.url` est configurée, et `import.sql` n'est pas chargé. Les tables sont créées par `schema-management.strategy=update`.

Pour livrer l'application dans un conteneur, le fichier `src/main/docker/Dockerfile.jvm` généré au chapitre 1 contient la marche à suivre ; c'est l'étape naturelle suivante, hors du périmètre de ce livre.

<div class="box clair" markdown="1">
Et dans Java EE ?

Le même service, sur WildFly, serait un EJB ou un bean CDI `@Transactional`, avec une source de données déclarée dans le serveur, et le tout déployé dans un `.war`. Les annotations sont presque les mêmes ; c'est tout l'outillage autour qui a fondu : pas de serveur, pas de déploiement, une base de test fournie automatiquement.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — L'API complète

1. Écrivez `ServiceEmprunt`, `EmpruntRepository`, `EmpruntDto`, `DemandeEmprunt` et `EmpruntResource`.
2. Ajoutez `JournalEmprunts` (chapitre 3) et vérifiez dans le journal la ligne « Emprunt n° 1 : … » après un emprunt.
3. Écrivez `HorlogeDeTest` et `RetardTest`, puis lancez `./mvnw test`.
4. Suivez les trois étapes de la section « En production », appelez `POST /livres` puis `GET /livres`, et vérifiez que les données survivent à un redémarrage.
</div>

<div class="box exo" markdown="1">
Défis

1. ★★ **Prolonger.** Ajoutez `POST /emprunts/{id}/prolongation`, qui repousse la fin prévue de 7 jours. C'est refusé (409) si l'emprunt est rendu, en retard ou déjà prolongé une fois.
2. ★★ **Les plus empruntés.** Ajoutez une méthode qui renvoie les 3 titres les plus empruntés, avec une requête HQL `group by … order by count(e) desc` passée à `getEntityManager()`.
3. ★★ **L'historique.** Ajoutez un point d'accès qui renvoie tous les emprunts d'un membre, rendus ou non.
</div>

<div class="box retenir" markdown="1">
À retenir

- Les règles vivent dans un service `@ApplicationScoped` transactionnel ; les ressources ne font que traduire HTTP ↔ Java.
- Les tests créent leurs données ; une horloge injectée permet de tester le passage du temps.
- `java -jar` active le profil `prod` : vraie base, pas de Dev Services, pas d'`import.sql`.
- Vous avez maintenant une API complète, testée, prête à être mise en conteneur.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés ne sont qu'**une** solution possible. Tous ont été compilés et testés avec Java 17 et Quarkus 3.27, sauf les réponses de réflexion et les manipulations de configuration ou de Docker, signalées comme telles.

## Chapitre 0

**Exercice 1** — Docker : il ne sert qu'aux Dev Services, qui démarrent PostgreSQL à partir du chapitre 4.

**Exercice 2** — Par exemple : lire les annotations des classes, trouver les beans et vérifier les injections, préparer Hibernate (liste des entités, métadonnées).

**Exercice 3** — L'application embarque son propre serveur HTTP (fourni par les extensions) : le jar contient tout ce qu'il faut pour répondre aux requêtes. Une application Java EE ne contient que le code métier ; les implémentations sont dans le serveur.

**Mini-projet 0** — Réponse libre ; la fiche reprend le tableau des outils et les deux pièges du chapitre.

## Chapitre 1

**Exercices 1 et 3** — La ressource complète :

```java
@Path("/hello")
public class GreetingResource {

    @ConfigProperty(name = "bibliotheque.accueil")   // lu dans application.properties
    String accueil;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return accueil;
    }

    @GET
    @Path("/{nom}")
    @Produces(MediaType.TEXT_PLAIN)
    public String bonjour(@PathParam("nom") String nom) {
        return "Bonjour " + nom + " !";
    }
}
```

En mode dev, une modification de `application.properties` est prise en compte à la requête suivante, comme le code.

**Mini-projet 1**

```java
/** Une seule instance pour toute l'application : le compteur est partagé par toutes les requêtes. */
@ApplicationScoped
public class Accueil {

    private final AtomicLong visites = new AtomicLong();

    public Visite accueillir() {
        return new Visite("Bienvenue !", visites.incrementAndGet());
    }

    public record Visite(String message, long visites) { }
}
```

```java
@Path("/accueil")
public class AccueilResource {

    @Inject
    Accueil accueil;

    @GET
    public Accueil.Visite get() {
        return accueil.accueillir();       // le record est converti en JSON automatiquement
    }
}
```

**Exercice 2** et test du mini-projet :

```java
@QuarkusTest
class GreetingResourceTest {

    @Test
    void accueilConfigurable() {
        given().when().get("/hello").then().statusCode(200).body(is("Bienvenue à la bibliothèque"));
    }

    @Test
    void bonjourAvecUnNom() {
        given().when().get("/hello/Awa").then().statusCode(200).body(is("Bonjour Awa !"));
    }

    @Test
    void lesVisitesSontComptees() {
        long avant = given().when().get("/accueil").then().statusCode(200)
                .extract().jsonPath().getLong("visites");
        given().when().get("/accueil").then().statusCode(200).body("visites", is((int) (avant + 1)));
    }
}
```

## Chapitre 2

**Exercices 1 à 3**

```java
@GET
public List<LivreDto> lister(@QueryParam("genre") String genre) {           // exercice 3
    List<LivreDto> tous = catalogue.tous();
    return genre == null ? tous : tous.stream().filter(l -> genre.equals(l.genre())).toList();
}
```

```java
    @GET
    @Path("/nombre")                                                             // exercice 1
    public Map<String, Integer> nombre() {
        return Map.of("nombre", catalogue.tous().size());
    }

    @PUT
    @Path("/{isbn}")                                                             // exercice 2
    public LivreDto modifier(@PathParam("isbn") String isbn, @Valid LivreDto livre) {
        trouver(isbn);                                  // 404 si absent
        if (!isbn.equals(livre.isbn())) {
            throw new RegleMetierException("l'ISBN ne peut pas être modifié");
        }
        catalogue.sauver(livre);
        return livre;
    }
}
```

**Mini-projet 2**

```java
/** Les données partagées vivent dans un bean @ApplicationScoped, pas dans la ressource REST. */
@ApplicationScoped
public class RegistreMembres {

    private final Map<Long, Membre> membres = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Membre> tous() {
        return List.copyOf(membres.values());
    }

    public Optional<Membre> trouver(long id) {
        return Optional.ofNullable(membres.get(id));
    }

    public Membre inscrire(String nom, String email) {
        Membre m = new Membre(sequence.incrementAndGet(), nom, email);
        membres.put(m.id(), m);
        return m;
    }
}
```

```java
@Path("/membres")
public class MembreResource {

    private final RegistreMembres registre;

    MembreResource(RegistreMembres registre) {
        this.registre = registre;
    }

    @GET
    public List<Membre> lister() {
        return registre.tous();
    }

    @GET
    @Path("/{id}")
    public Membre trouver(@PathParam("id") long id) {
        return registre.trouver(id)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun membre n° " + id));
    }

    @POST
    public Response inscrire(@Valid NouveauMembre nouveau) {
        Membre m = registre.inscrire(nouveau.nom(), nouveau.email());
        return Response.created(URI.create("/membres/" + m.id())).entity(m).build();
    }
}
```

`Membre` et `NouveauMembre` sont deux records : `Membre(long id, String nom, String email)` et `NouveauMembre(@NotBlank String nom, @NotBlank @Email String email)`.

## Chapitre 3

**Exercice 1**

```java
@Path("/accueil")
public class AccueilResource {
    private final Accueil accueil;

    AccueilResource(Accueil accueil) {
        this.accueil = accueil;
    }

    @GET
    public Accueil.Visite get() {
        return accueil.accueillir();
    }
}
```

**Exercice 2**

```java
@ApplicationScoped
@Identifier("etudiant")
public class PolitiqueEtudiant implements PolitiqueRetard {

    @Override
    public double penalite(long joursDeRetard) {
        return Math.min(joursDeRetard * 0.20, 5.0);
    }
}
```

`PolitiqueStandard` n'a pas de qualificateur : elle reste l'implémentation « par défaut », injectée par un simple `@Inject PolitiqueRetard`. Pour obtenir l'autre :

```java
@Inject
@Identifier("etudiant")
PolitiqueRetard politiqueEtudiant;
```

**Exercice 3**

```java
@ApplicationScoped
public class OuvertureBibliotheque {

    void auDemarrage(@Observes StartupEvent evenement, CatalogueEnMemoire catalogue) {
        Log.infof("Bibliothèque ouverte : %d livres au catalogue", catalogue.tous().size());
    }
}
```

Une méthode observatrice peut recevoir d'autres beans en paramètres : CDI les injecte. Une fois la base en place, la même méthode peut compter avec `Livre.count()`, à condition d'être annotée `@Transactional`, car il faut une transaction (ou un contexte de requête) pour lire la base au démarrage.

**Mini-projet 3**

```java
@InterceptorBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Chronometre { }
```

```java
/** Mini-projet 3 : CDI appelle cette méthode AUTOUR de chaque méthode annotée @Chronometre. */
@Chronometre
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class ChronometreInterceptor {

    public static final AtomicLong APPELS = new AtomicLong();

    @AroundInvoke
    Object mesurer(InvocationContext contexte) throws Exception {
        long debut = System.nanoTime();
        try {
            return contexte.proceed();                 // exécute la vraie méthode
        } finally {
            APPELS.incrementAndGet();
            long ms = (System.nanoTime() - debut) / 1_000_000;
            Log.infof("%s a pris %d ms", contexte.getMethod().getName(), ms);
        }
    }
}
```

On l'applique en annotant une méthode d'un bean, par exemple `@Chronometre` sur `ServiceEmprunt.emprunter`. Un appel interne `this.emprunter(...)` ne déclencherait pas l'intercepteur.

## Chapitre 4

*(Manipulations de configuration et de Docker, à constater sur votre poste.)*

**Exercice 1** — Le conteneur a disparu : Quarkus l'arrête et le supprime quand l'application s'arrête.

**Exercice 2** — `quarkus.datasource.devservices.image-name=postgres:16`.

**Exercice 3** — Sans Dev Services et sans `jdbc.url`, Quarkus n'a aucune base à laquelle se connecter : le démarrage échoue en signalant que la source de données n'est pas configurée.

**Mini-projet 4**

```properties
%dev.quarkus.datasource.username=bibliotheque
%dev.quarkus.datasource.password=bibliotheque
%dev.quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/bibliotheque
%dev.quarkus.hibernate-orm.schema-management.strategy=update
```

Avec `update`, les tables et les données survivent aux redémarrages ; avec la valeur automatique `drop-and-create`, tout serait recréé à chaque fois.

## Chapitre 5

**Exercice 1** — `INSERT INTO Membre (id, nom, email) VALUES (3, 'Yao Kouamé', 'yao@exemple.fr');`, placé **avant** la ligne `ALTER SEQUENCE Membre_SEQ RESTART WITH 100;`.

**Exercice 2**

```java
@Path("/statistiques")
public class StatistiquesResource {

    private final EntityManager em;

    StatistiquesResource(EntityManager em) {
        this.em = em;
    }

    @GET
    @Path("/genres")
    public Map<String, Long> parGenre() {
        List<Object[]> lignes = em.createQuery(
                "select l.genre, count(l) from Livre l group by l.genre", Object[].class)
                .getResultList();
        Map<String, Long> resultat = new TreeMap<>();
        for (Object[] ligne : lignes) {
            resultat.put(ligne[0] == null ? "sans genre" : (String) ligne[0], (Long) ligne[1]);
        }
        return resultat;
    }
}
```

**Exercice 3** — Hibernate refuse d'écrire hors transaction : l'appel lève une exception qui signale qu'aucune transaction n'est en cours. Il suffit d'ajouter `@Transactional` sur la méthode (appelée depuis un autre bean).

**Mini-projet 5**

```java
@Entity
public class Avis extends PanacheEntity {

    @ManyToOne(optional = false)
    public Livre livre;

    public int note;

    public String commentaire;
}
```

```java
@Path("/avis/{isbn}")
public class AvisResource {

    public record AvisDto(@Min(1) @Max(5) int note, String commentaire) { }

    @POST
    @Transactional
    public Response donner(@PathParam("isbn") String isbn, @Valid AvisDto dto) {
        Avis avis = new Avis();
        avis.livre = livre(isbn);
        avis.note = dto.note();
        avis.commentaire = dto.commentaire();
        avis.persist();
        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

    @GET
    public List<AvisDto> lister(@PathParam("isbn") String isbn) {
        List<Avis> avis = Avis.list("livre", livre(isbn));
        return avis.stream().map(a -> new AvisDto(a.note, a.commentaire)).toList();
    }

    @GET
    @Path("/moyenne")
    public Map<String, Double> moyenne(@PathParam("isbn") String isbn) {
        List<AvisDto> avis = lister(isbn);
        double moyenne = avis.stream().mapToInt(AvisDto::note).average().orElse(0);
        return Map.of("moyenne", moyenne);
    }

    private static Livre livre(String isbn) {
        return Livre.parIsbn(isbn)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
    }
}
```

## Chapitre 6

**Exercice 1**

```java
public static List<Livre> parGenre(String genre) {
    return list("genre", Sort.by("annee"), genre);
}
```

**Exercice 2** — `Livre.count("auteur", "Voltaire")`.

**Exercice 3**

```java
public List<Membre> rechercher(String debut) {
    return list("lower(nom) like ?1", debut.toLowerCase() + "%");
}
```

**Mini-projet 6**

```java
@Path("/catalogue")
public class PageResource {

    public record PageDeLivres(int numero, int pages, long total, List<LivreDto> livres) { }

    @GET
    public PageDeLivres page(@QueryParam("numero") @DefaultValue("0") int numero,
                             @QueryParam("taille") @DefaultValue("10") int taille) {
        PanacheQuery<Livre> requete = Livre.findAll(Sort.by("titre"));
        List<Livre> livres = requete.page(Page.of(numero, taille)).list();
        return new PageDeLivres(numero, requete.pageCount(), requete.count(),
                livres.stream().map(LivreDto::depuis).toList());
    }
}
```

## Chapitre 7

**Défi 1** — Dans `Emprunt`, deux méthodes :

```java
public boolean dejaProlonge(int dureeNormale) {
    return finPrevue.isAfter(debut.plusDays(dureeNormale));
}

public void prolonger(int jours) {
    this.finPrevue = finPrevue.plusDays(jours);
}
```

Dans `ServiceEmprunt` :

```java
@Transactional
public Emprunt prolonger(Long idEmprunt) {
    Emprunt emprunt = emprunts.findByIdOptional(idEmprunt)
            .orElseThrow(() -> new RessourceIntrouvableException("aucun emprunt n° " + idEmprunt));
    if (!emprunt.enCours()) {
        throw new RegleMetierException("l'emprunt n° " + idEmprunt + " est déjà rendu");
    }
    if (emprunt.joursDeRetard(aujourdhui()) > 0) {
        throw new RegleMetierException("impossible de prolonger un emprunt en retard");
    }
    if (emprunt.dejaProlonge(DUREE_JOURS)) {
        throw new RegleMetierException("l'emprunt n° " + idEmprunt + " a déjà été prolongé");
    }
    emprunt.prolonger(7);
    return emprunt;
}
```

et dans `EmpruntResource` :

```java
@POST
@Path("/{id}/prolongation")
public EmpruntDto prolonger(@PathParam("id") Long id) {
    return EmpruntDto.depuis(service.prolonger(id));
}
```

**Défi 2** — Dans `EmpruntRepository` :

```java
public List<String> titresLesPlusEmpruntes(int n) {
    return getEntityManager().createQuery(
            "select e.livre.titre from Emprunt e group by e.livre.titre order by count(e) desc, e.livre.titre",
            String.class)
            .setMaxResults(n)
            .getResultList();
}
```

**Défi 3** — La méthode `duMembre` du dépôt existe déjà :

```java
@GET
@Path("/membre/{idMembre}")
public List<EmpruntDto> historique(@PathParam("idMembre") Long idMembre) {
    return emprunts.duMembre(idMembre).stream().map(EmpruntDto::depuis).toList();
}
```

# Aide-mémoire : commandes et propriétés {.annexe .b}

## Commandes Maven

| Commande | Effet |
|---|---|
| `mvn io.quarkus.platform:quarkus-maven-plugin:3.27.6.1:create -DprojectGroupId=… -DprojectArtifactId=… -DplatformVersion=3.27.6.1 -DjavaVersion=17 -Dextensions=…` | créer un projet |
| `./mvnw quarkus:dev` | mode dev (rechargement à chaud, Dev UI, tests continus) |
| `./mvnw quarkus:add-extension -Dextensions="a,b"` | ajouter des extensions |
| `./mvnw quarkus:list-extensions` | lister les extensions disponibles |
| `./mvnw test` | lancer les tests |
| `./mvnw package` | fabriquer `target/quarkus-app/quarkus-run.jar` |
| `java -jar target/quarkus-app/quarkus-run.jar` | lancer en production (profil `prod`) |

Sous Windows : `mvnw.cmd` au lieu de `./mvnw`, et dans PowerShell, chaque `-D…` entre guillemets.

## Touches du mode dev

| Touche | Effet |
|---|---|
| `r` | lancer / relancer les tests |
| `s` | forcer un redémarrage complet |
| `e` | modifier les arguments de la ligne de commande |
| `h` | aide |
| `q` | quitter |

## Adresses utiles

| Adresse | Contenu |
|---|---|
| `http://localhost:8080/` | l'application (port 8081 en test) |
| `http://localhost:8080/q/dev-ui/` | la Dev UI (mode dev uniquement) |
| port 5005 | le débogueur du mode dev |

## Propriétés

| Propriété | Rôle |
|---|---|
| `quarkus.http.port` / `quarkus.http.test-port` | port de l'application / des tests (`0` = au hasard) |
| `quarkus.datasource.db-kind` | type de base |
| `quarkus.datasource.jdbc.url`, `.username`, `.password` | connexion (éteint les Dev Services) |
| `quarkus.datasource.devservices.image-name` | image Docker des Dev Services |
| `quarkus.devservices.enabled` | interrupteur général des Dev Services |
| `quarkus.hibernate-orm.schema-management.strategy` | `none`, `create`, `drop-and-create`, `drop`, `update`, `validate` |
| `quarkus.hibernate-orm.sql-load-script` | script de données (`import.sql` par défaut en dev et test) |
| `quarkus.hibernate-orm.log.sql` | afficher le SQL |
| préfixes `%dev.`, `%test.`, `%prod.` | valeur réservée à un profil |

## Annotations par chapitre

| Chapitre | Annotations |
|---|---|
| 1 | `@QuarkusTest`, `@ConfigProperty` |
| 2 | `@Path`, `@GET`, `@POST`, `@PUT`, `@DELETE`, `@PathParam`, `@QueryParam`, `@DefaultValue`, `@Valid`, `@NotBlank`, `@Size`, `@Pattern`, `@Positive`, `@Email`, `@ServerExceptionMapper` |
| 3 | `@ApplicationScoped`, `@Singleton`, `@RequestScoped`, `@Dependent`, `@Inject`, `@Produces`, `@Identifier`, `@Alternative`, `@Priority`, `@Observes`, `@PostConstruct`, `@PreDestroy`, `@Unremovable`, `@InterceptorBinding`, `@Interceptor`, `@AroundInvoke` |
| 5 | `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`, `@ManyToOne`, `@Transactional` |

# Quarkus 3.27 et les guides en ligne · sources {.annexe .c}

## Ce qui diffère entre les guides en ligne et ce livre

Les guides de quarkus.io décrivent Quarkus 4. Ce livre utilise Quarkus 3.27 (LTS), pour rester sur Java 17.

| Sujet | Guides en ligne (Quarkus 4) | Ce livre (Quarkus 3.27) |
|---|---|---|
| Version de Java | 21 minimum | 17 |
| Créer un projet | `quarkus create app …`, code.quarkus.io | plugin Maven avec `-DplatformVersion=3.27.6.1 -DjavaVersion=17` |
| Dépendance de test | `quarkus-junit` | `quarkus-junit5` |
| Données de démarrage | `data.sql` et `schema.sql` (`import.sql` déprécié) | `import.sql` (propriété `sql-load-script`) |
| Image PostgreSQL des Dev Services | `postgres:18` | `postgres:17` |
| Construire | `./mvnw install` | `./mvnw package` (`install` marche aussi) |
| Gestion du schéma | `quarkus.hibernate-orm.schema-management.strategy` | **identique** |

## Sources

Ce livre a été écrit à partir des guides officiels suivants (consultés en décembre 2026), reformulés et adaptés à Quarkus 3.27 ; le code a été réécrit et testé.

| Chapitre | Guide |
|---|---|
| tous | Liste des guides — https://quarkus.io/guides/ |
| 0 | Outillage — https://quarkus.io/guides/tooling/ |
| 0 | Outils pour l'IDE — https://quarkus.io/guides/ide-tooling/ |
| 1 (et 2, pour REST) | Premiers pas — https://quarkus.io/guides/getting-started/ |
| 3 | Introduction à CDI — https://quarkus.io/guides/cdi/ |
| 3 | Référence CDI — https://quarkus.io/guides/cdi-reference/ |
| 4 | Seconde application avec Dev Services — https://quarkus.io/guides/getting-started-dev-services/ |
| 4 | Dev Services — https://quarkus.io/guides/dev-services/ |
| 5 | Hibernate ORM, mise en place et configuration — https://quarkus.io/guides/hibernate-orm/#setting-up-and-configuring-hibernate-orm |
| 5 | Hibernate ORM, stratégie de gestion du schéma — https://quarkus.io/guides/hibernate-orm/#quarkus-hibernate-orm_quarkus-hibernate-orm-schema-management-strategy |
| 6 | Hibernate ORM avec Panache — https://quarkus.io/guides/hibernate-orm-panache/ |
| 6 | Martin Fowler, *Active Record* — https://www.martinfowler.com/eaaCatalog/activeRecord.html |
| 6 | Martin Fowler, *Repository* — https://martinfowler.com/eaaCatalog/repository.html |
