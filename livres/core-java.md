% Core Java : les fondations et les nouveautés modernes
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Core Java<br>des fondations aux nouveautés modernes</div>
  <div class="s">Java 8 → 17 : interfaces, génériques, collections, exceptions, lambdas, streams, annotations<br>Java 17 (LTS) : records, classes scellées, pattern matching, concurrence<br>Aperçu de Java 21 : switch sur les types, threads virtuels</div>
  <div class="rule"></div>
  <div class="m">Projet fil rouge : une mini-bibliothèque en Java pur<br>Le pont vers Java EE et Quarkus, chapitre par chapitre</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre s'adresse à quelqu'un qui connaît les bases de Java (variables, `if`, boucles, classes, objets) et qui veut maîtriser les outils utilisés **tous les jours** dans les applications d'entreprise : en Java EE comme en Quarkus, tout repose sur ces notions. Un framework comme Quarkus devient beaucoup moins « magique » une fois qu'on a compris les annotations, la réflexion, les génériques ou les lambdas.

Chaque chapitre suit le même plan :

| Rubrique | Ce que vous y trouvez |
|---|---|
| **Objectifs** | Ce que vous saurez faire à la fin du chapitre |
| **En clair** | L'idée en deux phrases, avec une comparaison de la vie courante |
| Explications et schémas | Le fonctionnement, étape par étape, avec du code court |
| **Piège** | L'erreur que tout le monde fait au début |
| **Et dans Java EE / Quarkus ?** | Où vous recroiserez cette notion dans un vrai projet |
| **TP guidé** | On construit ensemble une pièce du projet fil rouge |
| **Exercices** | 3 exercices du plus simple au plus difficile |
| **Mini-projet** | Un petit programme complet à réaliser seul |
| **À retenir** | Les 4 ou 5 idées à garder en tête |

Les exercices sont notés de ★ (application directe) à ★★★ (il faut chercher), et la plupart donnent la **sortie attendue** : vous savez tout de suite si vous avez juste.

Les **corrigés** de tous les exercices et mini-projets se trouvent en **annexe A**. L'**annexe B** récapitule où chaque notion réapparaît dans Java EE et Quarkus. Cherchez d'abord par vous-même : c'est en se trompant qu'on apprend.

## Sommaire

<div class="toc">
<p class="tp-part">Pour démarrer</p>
<p><span class="n">0</span>L'atelier : Maven, JUnit et la boîte à outils moderne</p>
<p class="tp-part">Partie 1 — Core Java Foundations (Java 8 → 17)</p>
<p><span class="n">1</span>Interfaces et méthodes par défaut</p>
<p><span class="n">2</span>Génériques et collections</p>
<p><span class="n">3</span>La gestion des exceptions</p>
<p><span class="n">4</span>Lambdas, Streams et Optional</p>
<p><span class="n">5</span>Annotations et réflexion</p>
<p class="tp-part">Partie 2 — Modern Core Java Features (Java 17, aperçu de Java 21)</p>
<p><span class="n">6</span>Les records</p>
<p><span class="n">7</span>Classes scellées et pattern matching</p>
<p><span class="n">8</span>Concurrence et threads virtuels</p>
<p><span class="n">9</span>Projet de synthèse : la bibliothèque complète</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>De Core Java à Java EE et Quarkus</p>
</div>

## Le projet fil rouge : une mini-bibliothèque

D'un chapitre à l'autre, nous construisons une petite bibliothèque municipale : des **livres**, des **membres** et des **emprunts**. Ce même domaine sert aussi de fil rouge au livre *Apprendre Quarkus*. Ce que vous construisez ici en Java pur, vous le retrouverez donc en API REST avec base de données.

## Installer son poste

1. Installez un **JDK 17** (par exemple Eclipse Temurin 17). Java 17 est une version **LTS** (*Long Term Support*) : maintenue pendant des années, c'est la version que l'on trouve dans la plupart des projets d'entreprise. **Tout le code du livre fonctionne avec Java 17.** Seuls les encadrés « Aperçu Java 21 » demandent une version plus récente, pour ceux qui veulent essayer.
2. Vérifiez l'installation dans un terminal : `java -version` doit afficher `17`.
3. Utilisez IntelliJ IDEA (Community suffit) ou VS Code avec l'extension Java.
4. Pour les petits essais, `jshell` (fourni avec le JDK) permet de taper du Java ligne par ligne, sans créer de projet.

Depuis Java 11, un fichier seul se lance directement, sans compilation séparée : `java Main.java`. C'est idéal pour les petits exercices. Pour le projet fil rouge, nous utiliserons un **projet Maven** avec des **tests JUnit** (chapitre 0), comme dans un vrai projet d'entreprise.

</section>

# L'atelier : Maven, JUnit et la boîte à outils moderne {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- créer un projet Maven et comprendre son organisation ;
- écrire et lancer des tests automatiques avec JUnit 5 ;
- utiliser `var`, le switch-expression et les blocs de texte ;
- manipuler des dates avec `java.time` (`LocalDate`, `ChronoUnit`…).
</div>

<div class="box clair" markdown="1">
En clair

**Maven** est le chef de chantier du projet : il range les fichiers selon un plan standard, télécharge les bibliothèques dont vous avez besoin, puis compile et lance les tests avec une seule commande. **JUnit** est le contrôle qualité automatique : de petits programmes qui vérifient que votre code donne le bon résultat, à relancer après chaque modification.
</div>

## Un projet Maven

<figure>
<svg viewBox="0 0 620 200" xmlns="http://www.w3.org/2000/svg" font-family="Consolas, monospace" font-size="12.5">
<g fill="#1f2328"><text x="20" y="25" font-weight="bold">bibliotheque/</text><text x="40" y="50">├── pom.xml</text><text x="40" y="75">├── src/</text><text x="70" y="100">├── main/java/bibliotheque/…</text><text x="70" y="125">└── test/java/bibliotheque/…</text><text x="40" y="150">└── target/</text></g>
<g font-family="Segoe UI, Arial" font-size="11.5">
<rect x="330" y="36" width="270" height="22" rx="4" fill="#eef6ff" stroke="#2f7ed8"/><text x="340" y="51">la « fiche » du projet : nom, Java, dépendances</text>
<rect x="330" y="86" width="270" height="22" rx="4" fill="#f1faf3" stroke="#2e9b4f"/><text x="340" y="101">votre code (livré)</text>
<rect x="330" y="111" width="270" height="22" rx="4" fill="#fbf8ee" stroke="#c79a12"/><text x="340" y="126">vos tests (jamais livrés)</text>
<rect x="330" y="136" width="270" height="22" rx="4" fill="#f4f5f7" stroke="#8a96a3"/><text x="340" y="151">fabriqué par Maven : ne pas modifier</text></g>
<g stroke="#8a96a3" stroke-dasharray="4 3"><line x1="130" y1="46" x2="328" y2="46"/><line x1="290" y1="96" x2="328" y2="96"/><line x1="290" y1="121" x2="328" y2="121"/><line x1="120" y1="146" x2="328" y2="146"/></g>
<text x="310" y="190" font-family="Segoe UI, Arial" font-size="11" fill="#555" text-anchor="middle">même plan dans tous les projets Maven, Quarkus compris</text>
</svg>
<figcaption>Figure 0.1 — L'organisation standard d'un projet Maven.</figcaption>
</figure>

Dans IntelliJ : *File → New → Project → Maven* (ou *Java* avec le système de build *Maven*). Remplacez ensuite le `pom.xml` par celui-ci :

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>fr.exemple</groupId>          <!-- qui : votre organisation -->
    <artifactId>bibliotheque</artifactId>  <!-- quoi : le nom du projet -->
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>                        <!-- JUnit, seulement pour les tests -->
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.10.3</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>                        <!-- celui qui lance les tests -->
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.5</version>
            </plugin>
        </plugins>
    </build>
</project>
```

| Commande | Ce qu'elle fait |
|---|---|
| `mvn compile` | compile `src/main/java` dans `target/classes` |
| `mvn test` | compile, puis lance tous les tests de `src/test/java` |
| `mvn package` | compile, teste, puis fabrique le `.jar` dans `target/` |
| `mvn clean` | efface `target/` pour repartir de zéro |

Dans IntelliJ, le panneau *Maven* (à droite) propose les mêmes commandes en double-clic, et la flèche verte à côté d'un test le lance seul.

## Premier test JUnit 5

Un test suit toujours le même schéma en trois temps, **Préparer – Agir – Vérifier** :

```java
package bibliotheque.outils;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CalendrierTest {

    @Test                                                   // « ceci est un test »
    void dateRetourDecaleeSiDimanche() {
        LocalDate debut = LocalDate.of(2026, 12, 6);        // préparer (un dimanche)
        LocalDate retour = Calendrier.dateRetour(debut, 14); // agir
        assertEquals(LocalDate.of(2026, 12, 21), retour);   // vérifier : attendu, obtenu
    }
}
```

| Outil JUnit | Rôle |
|---|---|
| `@Test` | marque une méthode de test |
| `assertEquals(attendu, obtenu)` | échoue si les deux valeurs diffèrent |
| `assertTrue(cond)` / `assertFalse(cond)` | vérifie une condition |
| `assertThrows(Type.class, () -> …)` | vérifie qu'une exception est bien levée |
| `@BeforeEach` | méthode exécutée avant **chaque** test (préparer des données neuves) |
| `@DisplayName("…")` | donne un nom lisible au test |

`mvn test` affiche à la fin : `Tests run: 4, Failures: 0, Errors: 0`. Un test qui échoue indique la valeur attendue et la valeur obtenue.

<div class="box piege" markdown="1">
Piège : tester avec la date du jour

Un test qui utilise `LocalDate.now()` passe aujourd'hui et échoue demain. Passez toujours la date **en paramètre** à vos méthodes (`emprunter(isbn, membre, date)`) : le test choisit alors une date fixe.
</div>

## La boîte à outils du Java moderne

### `var` : laisser le compilateur deviner le type (Java 10)

```java
var livres = new ArrayList<Livre>();       // le type est ArrayList<Livre>
var total = 0;                             // int
for (var livre : livres) { total += livre.getAnnee(); }
```

`var` ne marche que pour les **variables locales** initialisées sur la même ligne. Le type est fixé à la compilation : ce n'est **pas** du typage dynamique. Utilisez-le quand le type saute aux yeux à droite du `=`.

### Le switch-expression (Java 14)

```java
static String horaires(DayOfWeek jour) {
    return switch (jour) {                 // le switch RENVOIE une valeur
        case SUNDAY -> "fermé";
        case SATURDAY -> "9h-13h";
        default -> "9h-18h";
    };                                     // pas de break, pas d'oubli possible
}
```

Avec la flèche `->`, pas de `break` à oublier : un seul cas est exécuté. Si le switch doit renvoyer une valeur, le compilateur exige que tous les cas soient couverts. En Java 21, le même switch saura aussi tester des **types** (aperçu au chapitre 7).

### Les blocs de texte (Java 15)

```java
String ticket = """
        Livre  : %s
        Retour : %s
        """.formatted("Germinal", "28/12/2026");
```

Entre `"""` et `"""`, le texte s'écrit tel qu'il s'affichera, sans `\n` ni `+`. L'indentation commune est retirée automatiquement. C'est très pratique pour du JSON, du SQL ou des messages sur plusieurs lignes.

### Les dates avec `java.time` (Java 8)

| Classe | Représente | Exemple |
|---|---|---|
| `LocalDate` | une date sans heure | `LocalDate.of(2026, 12, 7)` |
| `LocalDateTime` | une date et une heure | `LocalDateTime.now()` |
| `DayOfWeek` | un jour de la semaine | `date.getDayOfWeek() == DayOfWeek.SUNDAY` |
| `Period` / `Duration` | une durée en jours / en heures et secondes | `Period.ofDays(21)`, `Duration.ofMinutes(90)` |
| `ChronoUnit` | compter un écart | `ChronoUnit.DAYS.between(debut, fin)` |
| `DateTimeFormatter` | afficher ou lire une date | `ofPattern("dd/MM/yyyy")` |

Ces objets sont **immuables** : `date.plusDays(21)` ne modifie pas `date`, mais renvoie une **nouvelle** date. Pensez à récupérer le résultat.

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

Un projet Quarkus **est** un projet Maven (ou Gradle), généré en un clic sur *code.quarkus.io*. Ses tests sont des tests JUnit 5 annotés `@QuarkusTest`, et les entités utilisent `LocalDate` pour leurs colonnes de date.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — Le projet bibliothèque et son premier test

1. Créez le projet Maven `bibliotheque` avec le `pom.xml` ci-dessus.
2. Dans `src/main/java/bibliotheque/outils/`, créez la classe `Calendrier` :

```java
public final class Calendrier {
    private Calendrier() { }                     // classe utilitaire : pas d'instance

    public static LocalDate dateRetour(LocalDate debut, int jours) {
        LocalDate retour = debut.plusDays(jours);
        return retour.getDayOfWeek() == DayOfWeek.SUNDAY ? retour.plusDays(1) : retour;
    }

    public static long joursDeRetard(LocalDate finPrevue, LocalDate retourEffectif) {
        return Math.max(0, ChronoUnit.DAYS.between(finPrevue, retourEffectif));
    }
}
```

3. Dans `src/test/java/bibliotheque/outils/`, créez `CalendrierTest` avec le test ci-dessus, plus un test qui vérifie qu'un emprunt de 21 jours commencé le lundi 7 décembre 2026 se rend le lundi 28.
4. Ajoutez un test pour `joursDeRetard` : 0 si le livre est rendu à temps, 5 s'il est rendu le 15 pour une fin prévue le 10.
5. Lancez `mvn test`. Sortie attendue : `Tests run: 3, Failures: 0`. Cassez volontairement une valeur attendue pour voir à quoi ressemble un échec.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ **Le ticket.** Avec `var` et un bloc de texte, affichez le ticket ci-dessous (titre, membre et date venant de variables).

```text
------ TICKET D'EMPRUNT ------
Livre  : Germinal
Membre : Awa
Retour : 2026-12-28
------------------------------
```

2. ★★ **Durée par type.** Écrivez `int dureeMax(String type)` avec un switch-expression : `"livre"` → 21, `"dvd"` → 7, `"magazine"` → 14, tout autre type → `IllegalArgumentException`. Écrivez deux tests, dont un avec `assertThrows`.
3. ★★ **Date en toutes lettres.** Affichez `LocalDate.of(2026, 12, 7)` sous la forme `lundi 7 décembre 2026`. *Indice : `DateTimeFormatter.ofPattern` avec `Locale.FRENCH`.*
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★★ — Les jours ouvrés

La bibliothèque est fermée le dimanche et les jours fériés. Écrivez `LocalDate ajouterJoursOuvres(LocalDate debut, int n, Set<LocalDate> feries)`, qui avance de `n` jours d'ouverture. Écrivez au moins 4 tests JUnit, dont :

- samedi 5 décembre 2026 + 1 jour ouvré → lundi 7 décembre (on saute le dimanche) ;
- jeudi 24 décembre 2026 + 1 jour ouvré, avec le 25 férié → samedi 26 décembre ;
- n'importe quelle date + 0 jour → la même date.
</div>

<div class="box retenir" markdown="1">
À retenir

- Maven impose un plan standard : `src/main/java` pour le code, `src/test/java` pour les tests, `pom.xml` pour la configuration.
- Un test JUnit, c'est préparer, agir, vérifier (`assertEquals(attendu, obtenu)`). On les lance tous avec `mvn test`.
- Ne jamais dépendre de `LocalDate.now()` dans le code à tester : passer la date en paramètre.
- `var`, le switch-expression et les blocs de texte rendent le code plus court sans le rendre moins sûr.
- Les dates de `java.time` sont immuables : `plusDays` renvoie une nouvelle date.
</div>

<h1 class="part">Core Java Foundations<br><span style="font-size:14pt;color:#555">Java 8 → 17</span></h1>
<p class="part-intro">Les cinq outils de base de tout développeur Java : les contrats (interfaces), les boîtes typées (génériques et collections), la gestion des erreurs (exceptions), la programmation fonctionnelle (lambdas et streams) et les étiquettes lues par les frameworks (annotations et réflexion).</p>

# Interfaces et méthodes par défaut {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- déclarer une interface et la faire implémenter par plusieurs classes ;
- écrire du code qui marche pour toutes les implémentations d'un contrat ;
- utiliser les méthodes `default`, `static` et `private` d'une interface ;
- résoudre un conflit entre deux méthodes par défaut.
</div>

<div class="box clair" markdown="1">
En clair

Une **interface** est un **contrat** : elle dit *ce que* l'objet sait faire, sans dire *comment*. Pensez à une prise électrique : n'importe quel appareil qui respecte la forme de la prise peut s'y brancher. Le mur ne sait pas si c'est une lampe ou un grille-pain.
</div>

## Déclarer et implémenter un contrat

```java
public interface Empruntable {
    boolean estDisponible();     // méthode abstraite : pas de corps
    void emprunter();
}

public class Livre implements Empruntable {
    private final String titre;
    private boolean disponible = true;

    public Livre(String titre) { this.titre = titre; }

    @Override public boolean estDisponible() { return disponible; }
    @Override public void emprunter() { disponible = false; }
    public String getTitre() { return titre; }
}
```

Une classe qui écrit `implements Empruntable` **promet** de fournir toutes les méthodes abstraites. Sinon, le compilateur refuse.

<figure>
<svg viewBox="0 0 600 210" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="13">
<rect x="200" y="10" width="200" height="70" rx="6" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/>
<text x="300" y="32" text-anchor="middle" font-style="italic" fill="#1d5fae">«interface»</text>
<text x="300" y="50" text-anchor="middle" font-weight="bold">Empruntable</text>
<text x="300" y="70" text-anchor="middle" font-size="11">estDisponible() · emprunter()</text>
<rect x="40" y="140" width="150" height="50" rx="6" fill="#fff" stroke="#0f3a5f" stroke-width="2"/>
<text x="115" y="170" text-anchor="middle" font-weight="bold">Livre</text>
<rect x="225" y="140" width="150" height="50" rx="6" fill="#fff" stroke="#0f3a5f" stroke-width="2"/>
<text x="300" y="170" text-anchor="middle" font-weight="bold">Dvd</text>
<rect x="410" y="140" width="150" height="50" rx="6" fill="#fff" stroke="#0f3a5f" stroke-width="2"/>
<text x="485" y="170" text-anchor="middle" font-weight="bold">Magazine</text>
<g stroke="#2f7ed8" stroke-width="2" stroke-dasharray="6 4" fill="none">
<line x1="115" y1="140" x2="270" y2="82"/><line x1="300" y1="140" x2="300" y2="82"/><line x1="485" y1="140" x2="330" y2="82"/></g>
<polygon points="300,80 294,92 306,92" fill="#2f7ed8"/>
<text x="460" y="112" font-size="11" fill="#555">« implements » = signe le contrat</text>
</svg>
<figcaption>Figure 1.1 — Trois classes différentes, un seul contrat. Le code qui manipule un <code>Empruntable</code> marche avec les trois.</figcaption>
</figure>

L'intérêt : un code écrit pour l'interface marche avec **toutes** les implémentations, même celles qui n'existent pas encore.

```java
void emprunterSiPossible(Empruntable e) {
    if (e.estDisponible()) e.emprunter();   // Livre, Dvd ou Magazine : peu importe
}
```

## Méthodes par défaut (Java 8)

Avant Java 8, ajouter une méthode à une interface cassait toutes les classes qui l'implémentaient. Une **méthode par défaut** (`default`) apporte un corps tout prêt : les classes en héritent gratuitement et peuvent la redéfinir si besoin.

```java
public interface Empruntable {
    boolean estDisponible();
    void emprunter();

    default int dureeMaxJours() { return 21; }      // valeur commune
    static Empruntable jamaisDisponible() {          // méthode statique utilitaire
        return new Empruntable() {
            public boolean estDisponible() { return false; }
            public void emprunter() { throw new IllegalStateException(); }
        };
    }
}
```

Une interface peut aussi contenir des **méthodes statiques** (des utilitaires liés au contrat) et, depuis Java 9, des méthodes **privées** qui factorisent le code des méthodes par défaut.

<div class="box piege" markdown="1">
Piège : le conflit de « diamant »

Si une classe implémente deux interfaces qui ont **la même** méthode par défaut, le compilateur refuse de choisir. Vous devez redéfinir la méthode et désigner vous-même la bonne version : `InterfaceA.super.methode()`.
</div>

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

On programme **toujours contre des interfaces** : `EntityManager`, `DataSource` et `PanacheRepository<T>` sont des interfaces, et c'est le framework qui fournit l'implémentation. Le livre Java EE l'a montré : les jars d'API ne contiennent que des interfaces, le serveur fournit le reste.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Les documents empruntables

1. Créez l'interface `Empruntable` ci-dessus, avec `dureeMaxJours()` par défaut à 21 jours.
2. Créez `Livre` et `Dvd`. Le DVD redéfinit `dureeMaxJours()` pour renvoyer 7.
3. Ajoutez une méthode `rendre()` dans le contrat et implémentez-la dans les deux classes.
4. Dans un `main`, mettez un livre et un DVD dans un tableau `Empruntable[]`, empruntez-les dans une boucle et affichez leur durée maximale.

```java
public static void main(String[] args) {
    Empruntable[] docs = { new Livre("Germinal"), new Dvd("Le Roi Lion") };
    for (Empruntable d : docs) {
        d.emprunter();
        System.out.println(d.getClass().getSimpleName() + " : " + d.dureeMaxJours() + " jours");
    }
}
// Livre : 21 jours
// Dvd : 7 jours
```
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ **Description.** Ajoutez à `Empruntable` une méthode par défaut `String etat()` qui renvoie `"disponible"` ou `"emprunté"` selon `estDisponible()`. *Sortie attendue pour un livre neuf, puis après `emprunter()` :* `disponible`, puis `emprunté`.
2. ★★ **Comparer des livres.** Faites implémenter `Comparable<Livre>` à `Livre` pour trier par titre, puis triez un tableau avec `Arrays.sort`. *Sortie attendue pour Zadig, Candide, Germinal :* `Candide, Germinal, Zadig`.
3. ★★ **Le diamant.** Écrivez deux interfaces `Notifiable` et `Archivable` qui ont chacune `default String info()`. Créez une classe qui implémente les deux et renvoie `"Notifiable + Archivable"` en combinant les deux versions.
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Les pénalités de retard

Créez une interface `PolitiqueRetard` avec une méthode `double penalite(int joursDeRetard)` et une méthode par défaut `boolean estEnRetard(int jours)` (vraie si `jours > 0`). Écrivez deux politiques :

- `PolitiqueStandard` : 0,50 € par jour ;
- `PolitiqueEtudiant` : 0,20 € par jour, plafonnée à 5 €.

Écrivez un `main` qui affiche les pénalités pour 3, 10 et 40 jours de retard, avec les deux politiques.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une interface est un contrat : elle dit *quoi*, les classes disent *comment*.
- Programmer contre l'interface (`Empruntable e`) rend le code valable pour toutes les implémentations.
- Une méthode `default` ajoute un comportement commun sans casser les classes existantes.
- En cas de conflit entre deux `default`, on redéfinit et on choisit avec `X.super.m()`.
</div>

# Génériques et collections {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- choisir entre `List`, `Set` et `Map` selon le besoin ;
- parcourir et modifier une collection sans erreur ;
- écrire une classe et une méthode génériques, avec une borne (`extends`) ;
- comprendre le rôle d'`equals` et de `hashCode`.
</div>

<div class="box clair" markdown="1">
En clair

Une **collection** est un sac qui contient des objets. Les **génériques** sont l'**étiquette** sur le sac : `List<Livre>` veut dire « ce sac ne contient que des livres ». Le compilateur vérifie l'étiquette, ce qui évite d'y glisser autre chose par erreur et de devoir convertir au moment de sortir un objet.
</div>

## Pourquoi les génériques ?

```java
List sansType = new ArrayList();           // avant Java 5
sansType.add("Germinal");
sansType.add(42);                            // accepté... hélas
String s = (String) sansType.get(1);         // plante à l'exécution : ClassCastException

List<String> titres = new ArrayList<>();    // avec génériques
titres.add("Germinal");
// titres.add(42);                          // refusé dès la compilation
String t = titres.get(0);                   // pas de conversion nécessaire
```

Le `<>` vide à droite (appelé « diamant ») laisse le compilateur deviner le type.

## Les trois familles de collections

<figure>
<svg viewBox="0 0 620 230" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<rect x="150" y="8" width="150" height="34" rx="5" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="225" y="30" text-anchor="middle" font-weight="bold">Collection&lt;E&gt;</text>
<rect x="460" y="8" width="140" height="34" rx="5" fill="#f6f1fb" stroke="#7b4bb3" stroke-width="2"/><text x="530" y="30" text-anchor="middle" font-weight="bold">Map&lt;K,V&gt;</text>
<rect x="30" y="80" width="150" height="34" rx="5" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="105" y="102" text-anchor="middle" font-weight="bold">List&lt;E&gt;</text>
<rect x="260" y="80" width="150" height="34" rx="5" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="335" y="102" text-anchor="middle" font-weight="bold">Set&lt;E&gt;</text>
<g stroke="#2f7ed8" stroke-width="2"><line x1="190" y1="42" x2="120" y2="80"/><line x1="260" y1="42" x2="320" y2="80"/></g>
<g fill="#fff" stroke="#0f3a5f" stroke-width="1.5">
<rect x="10" y="150" width="90" height="28" rx="4"/><rect x="110" y="150" width="90" height="28" rx="4"/>
<rect x="240" y="150" width="90" height="28" rx="4"/><rect x="340" y="150" width="90" height="28" rx="4"/>
<rect x="450" y="80" width="75" height="28" rx="4"/><rect x="535" y="80" width="75" height="28" rx="4"/></g>
<g text-anchor="middle"><text x="55" y="168">ArrayList</text><text x="155" y="168">LinkedList</text><text x="285" y="168">HashSet</text><text x="385" y="168">TreeSet</text><text x="487" y="98">HashMap</text><text x="572" y="98">TreeMap</text></g>
<g stroke="#0f3a5f" stroke-width="1.2"><line x1="80" y1="114" x2="55" y2="150"/><line x1="130" y1="114" x2="155" y2="150"/><line x1="310" y1="114" x2="285" y2="150"/><line x1="360" y1="114" x2="385" y2="150"/><line x1="515" y1="42" x2="487" y2="80"/><line x1="545" y1="42" x2="572" y2="80"/></g>
<g font-size="11" fill="#555" text-anchor="middle"><text x="105" y="200">ordonnée, doublons permis</text><text x="105" y="215">accès par position : get(0)</text>
<text x="335" y="200">pas de doublons</text><text x="335" y="215">HashSet : rapide · TreeSet : trié</text>
<text x="530" y="135">clé → valeur</text><text x="530" y="150">ISBN → Livre</text></g>
</svg>
<figcaption>Figure 2.1 — List, Set et Map : on choisit selon la question « ordre ? doublons ? recherche par clé ? »</figcaption>
</figure>

| Besoin | Choix | Exemple |
|---|---|---|
| Une suite ordonnée, avec des doublons possibles | `ArrayList` | l'historique des emprunts |
| Des éléments uniques | `HashSet` (ou `TreeSet` pour qu'ils soient triés) | les genres disponibles |
| Retrouver un objet par une clé | `HashMap` (ou `TreeMap` pour des clés triées) | ISBN → livre |

```java
Map<String, Livre> catalogue = new HashMap<>();
catalogue.put("978-2070360024", new Livre("L'Étranger"));
Livre l = catalogue.get("978-2070360024");          // null si absent
catalogue.getOrDefault("inconnu", null);
for (Map.Entry<String, Livre> e : catalogue.entrySet()) {
    System.out.println(e.getKey() + " -> " + e.getValue().getTitre());
}
List<String> fixes = List.of("roman", "bd");        // liste NON modifiable (Java 9)
```

## Écrire ses propres types génériques

```java
public class Boite<T> {                 // T = « un type qu'on choisira plus tard »
    private T contenu;
    public void ranger(T objet) { contenu = objet; }
    public T sortir() { return contenu; }
}

Boite<Livre> b = new Boite<>();
b.ranger(new Livre("Candide"));
Livre l = b.sortir();
```

On peut aussi écrire une **méthode** générique et **borner** le type : `<T extends Comparable<T>>` signifie « n'importe quel `T`, à condition qu'on puisse le comparer ».

```java
static <T extends Comparable<T>> T plusPetit(T a, T b) {
    return a.compareTo(b) <= 0 ? a : b;
}
```

Le joker `? extends Document` dans un paramètre accepte une `List<Livre>` comme une `List<Dvd>` : on peut **lire** des `Document`, mais pas en ajouter.

<div class="box piege" markdown="1">
Piège : equals et hashCode

`HashSet` et `HashMap` utilisent `equals()` **et** `hashCode()` pour reconnaître deux objets égaux. Si vous redéfinissez l'un, redéfinissez l'autre. Sinon, deux livres « égaux » se retrouvent en double dans le `Set`. (Au chapitre 6, les records feront ce travail pour vous.)
</div>

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

Les génériques sont partout : `TypedQuery<Livre>`, `List<Livre>` renvoyée par une ressource REST, et surtout `PanacheRepository<Livre>` en Quarkus. Le mini-projet de ce chapitre vous fait écrire **votre propre** dépôt générique, pour voir comment cela fonctionne de l'intérieur.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Le catalogue

1. Ajoutez à `Livre` un `isbn`, un `auteur`, un `genre` et une `annee`, puis redéfinissez `equals` et `hashCode` sur l'ISBN (IntelliJ : *Code → Generate*).
2. Créez une classe `Bibliotheque` avec `Map<String, Livre> catalogue` et une méthode `ajouter(Livre)`.
3. Ajoutez `Set<String> genres()`, qui renvoie l'ensemble des genres sans doublon.
4. Ajoutez `List<Livre> parAuteur(String auteur)`.

```java
public Set<String> genres() {
    Set<String> resultat = new TreeSet<>();      // trié, sans doublon
    for (Livre l : catalogue.values()) resultat.add(l.getGenre());
    return resultat;
}
```
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ **Paire.** Écrivez une classe générique `Paire<A, B>` avec `premier()` et `second()`, puis créez une `Paire<String, Integer>`. *Sortie attendue :* `Germinal (1885)`.
2. ★★ **Maximum.** Écrivez `static <T extends Comparable<T>> T max(List<T> liste)`, qui lève une `IllegalArgumentException` si la liste est vide. *Sortie attendue pour `List.of(3, 9, 2)` :* `9`.
3. ★★ **Compter des mots.** À partir de `"le chat et le chien et le lapin"`, construisez une `Map<String, Integer>` qui donne le nombre d'occurrences de chaque mot (indice : `Map.merge`). *Sortie attendue avec une `TreeMap` :* `{chat=1, chien=1, et=2, lapin=1, le=3}`.
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Un dépôt générique en mémoire

Écrivez une interface `Identifiable<ID>` (avec une méthode `ID getId()`) et une classe `Depot<T extends Identifiable<ID>, ID>` qui stocke les objets dans une `Map<ID, T>` et propose `sauver(T)`, `Optional<T> trouver(ID)`, `List<T> tous()`, `boolean supprimer(ID)` et `long compter()`. Utilisez-le pour des `Livre` (avec l'ISBN comme identifiant) et des `Membre` (avec un `Long` comme identifiant). C'est exactement l'idée du *Repository* de Quarkus Panache.
</div>

<div class="box retenir" markdown="1">
À retenir

- `List` = ordre et doublons, `Set` = unicité, `Map` = recherche par clé.
- Les génériques (`List<Livre>`) font vérifier les types par le compilateur, sans conversion.
- `<T extends Comparable<T>>` borne un type générique ; `? extends` accepte des sous-types en lecture.
- Redéfinir `equals` impose de redéfinir `hashCode`.
</div>

# La gestion des exceptions {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer, attraper et propager une exception ;
- choisir entre exception vérifiée et non vérifiée ;
- créer ses propres exceptions métier ;
- fermer proprement une ressource avec try-with-resources.
</div>

<div class="box clair" markdown="1">
En clair

Une **exception** est une alarme : quand quelque chose tourne mal, la méthode **lance** (`throw`) une alarme qui **remonte** la pile des appels jusqu'à ce que quelqu'un l'**attrape** (`catch`). Si personne ne l'attrape, le programme s'arrête et affiche la trace de l'erreur.
</div>

<figure>
<svg viewBox="0 0 620 220" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<g text-anchor="middle">
<rect x="230" y="8" width="140" height="30" rx="5" fill="#f4f5f7" stroke="#555" stroke-width="2"/><text x="300" y="28" font-weight="bold">Throwable</text>
<rect x="60" y="70" width="140" height="30" rx="5" fill="#fff3f0" stroke="#d9472b" stroke-width="2"/><text x="130" y="90" font-weight="bold">Error</text>
<rect x="400" y="70" width="140" height="30" rx="5" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="470" y="90" font-weight="bold">Exception</text>
<rect x="290" y="140" width="160" height="30" rx="5" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="370" y="160" font-weight="bold">RuntimeException</text>
<rect x="470" y="140" width="140" height="30" rx="5" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="540" y="160" font-weight="bold">IOException…</text>
<g font-size="11" fill="#555"><text x="130" y="120">grave, on n'y touche pas</text><text x="130" y="134">(OutOfMemoryError)</text>
<text x="370" y="190">NON vérifiée : erreur de programmation</text><text x="370" y="204">NullPointer, IllegalArgument…</text>
<text x="540" y="190">VÉRIFIÉE : le compilateur</text><text x="540" y="204">oblige à la traiter</text></g></g>
<g stroke="#555" stroke-width="1.5"><line x1="270" y1="38" x2="150" y2="70"/><line x1="330" y1="38" x2="450" y2="70"/><line x1="450" y1="100" x2="380" y2="140"/><line x1="490" y1="100" x2="530" y2="140"/></g>
</svg>
<figcaption>Figure 3.1 — La famille des exceptions : vérifiées (checked) ou non vérifiées (unchecked).</figcaption>
</figure>

## Lancer, attraper, nettoyer

```java
public Livre trouver(String isbn) {
    Livre l = catalogue.get(isbn);
    if (l == null) throw new LivreIntrouvableException(isbn);   // on lance l'alarme
    return l;
}

try {
    Livre l = biblio.trouver("000");
    System.out.println(l.getTitre());
} catch (LivreIntrouvableException e) {                          // on l'attrape
    System.out.println("Désolé : " + e.getMessage());
} finally {
    System.out.println("toujours exécuté, erreur ou pas");
}
```

## Vérifiées ou non vérifiées ?

- Une exception **vérifiée** (qui hérite d'`Exception`) correspond à un problème **prévisible** que l'appelant doit gérer, par exemple un fichier absent. La méthode doit l'annoncer avec `throws`, et l'appelant doit l'attraper ou la relancer.
- Une exception **non vérifiée** (qui hérite de `RuntimeException`) signale en général un **bug** ou une règle métier violée. Rien n'oblige à l'annoncer.

```java
public class LivreIntrouvableException extends RuntimeException {
    public LivreIntrouvableException(String isbn) {
        super("Aucun livre avec l'ISBN " + isbn);
    }
}

public class EmpruntImpossibleException extends Exception {   // vérifiée
    public EmpruntImpossibleException(String message) { super(message); }
}

public void emprunter(String isbn) throws EmpruntImpossibleException {
    Livre l = trouver(isbn);
    if (!l.estDisponible()) throw new EmpruntImpossibleException(l.getTitre() + " est déjà emprunté");
    l.emprunter();
}
```

## try-with-resources (Java 7)

Tout ce qui doit être **fermé** (fichiers, connexions) implémente `AutoCloseable`. Si on le déclare entre les parenthèses du `try`, Java le ferme automatiquement, même en cas d'erreur :

```java
try (BufferedReader lecteur = Files.newBufferedReader(Path.of("catalogue.csv"))) {
    String ligne;
    while ((ligne = lecteur.readLine()) != null) { /* ... */ }
} catch (IOException e) {
    System.err.println("Lecture impossible : " + e.getMessage());
}   // lecteur.close() est appelé tout seul
```

<div class="box piege" markdown="1">
Piège : avaler l'exception

`catch (Exception e) { }` avec un bloc vide cache l'erreur : le programme continue dans un état faux et personne ne sait pourquoi. Au minimum, journalisez l'erreur. Mieux, n'attrapez que ce que vous savez traiter et laissez remonter le reste.
</div>

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

Une exception non vérifiée qui sort d'une méthode transactionnelle **annule la transaction**, mais pas une exception vérifiée (voir le livre Java EE, chapitre 9). En Quarkus, un `ExceptionMapper` transforme une `LivreIntrouvableException` en réponse HTTP 404.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Des emprunts sûrs

1. Créez `LivreIntrouvableException` (non vérifiée) et `EmpruntImpossibleException` (vérifiée).
2. Modifiez `Bibliotheque.trouver` et ajoutez `emprunter(String isbn)` comme ci-dessus.
3. Dans `main`, tentez d'emprunter deux fois le même livre, puis un ISBN inconnu. Affichez un message clair dans chaque cas, sans faire planter le programme.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ **Conversion sûre.** Écrivez `int versEntier(String s, int parDefaut)`, qui renvoie `parDefaut` si `Integer.parseInt` échoue. *Sorties attendues :* `versEntier("42", 0)` → `42`, `versEntier("abc", 0)` → `0`.
2. ★★ **Ordre de fermeture.** Créez une classe `Ressource implements AutoCloseable` qui affiche son nom à l'ouverture et à la fermeture. Ouvrez-en deux dans le même `try (...)`. Dans quel ordre se ferment-elles ?
3. ★★ **Quiz.** Que renvoie la méthode ci-dessous, et pourquoi ?

```java
static int quiz() {
    try { return 1; }
    finally { System.out.println("finally"); }
}
```
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — Importer un catalogue CSV

Lisez un fichier `catalogue.csv` (une ligne par livre : `isbn;titre;auteur;annee`). Une ligne invalide (mauvais nombre de colonnes, année non numérique) **ne doit pas** arrêter l'import : enregistrez l'erreur sous la forme « ligne 7 : année invalide » dans une liste et continuez. À la fin, affichez le nombre de livres importés et la liste des erreurs. Utilisez try-with-resources et créez une exception `LigneInvalideException`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une exception remonte la pile d'appels jusqu'au premier `catch` qui lui correspond.
- Vérifiée (`Exception`) : cas prévisible, à déclarer avec `throws`. Non vérifiée (`RuntimeException`) : bug ou règle violée.
- try-with-resources ferme automatiquement tout `AutoCloseable`.
- Ne jamais laisser un `catch` vide.
</div>

# Lambdas, Streams et Optional {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire une lambda et une référence de méthode ;
- reconnaître les interfaces fonctionnelles `Predicate`, `Function`, `Consumer`, `Supplier` ;
- construire un pipeline `filter` → `map` → `collect` et regrouper avec `groupingBy` ;
- remplacer les `null` par `Optional`.
</div>

<div class="box clair" markdown="1">
En clair

Une **lambda** est un petit morceau de code qu'on passe comme une valeur : « voici *comment* trier » ou « voici *quoi* garder ». Un **stream** est un **tapis roulant** : les éléments passent un par un dans une série de postes (filtrer, transformer, trier), puis on récupère le résultat. **Optional** est une boîte qui contient une valeur, ou rien du tout, et qui oblige à se demander « et si c'est vide ? ».
</div>

## Des lambdas aux interfaces fonctionnelles

Une lambda remplace une classe anonyme dont l'interface n'a qu'**une seule** méthode abstraite (une « interface fonctionnelle ») :

```java
// avant Java 8
Collections.sort(livres, new Comparator<Livre>() {
    public int compare(Livre a, Livre b) { return a.getTitre().compareTo(b.getTitre()); }
});
// avec une lambda
livres.sort((a, b) -> a.getTitre().compareTo(b.getTitre()));
// avec une référence de méthode
livres.sort(Comparator.comparing(Livre::getTitre));
```

| Interface | Méthode | Rôle | Exemple |
|---|---|---|---|
| `Predicate<T>` | `test(T) → boolean` | répondre oui ou non | `l -> l.getAnnee() > 2000` |
| `Function<T,R>` | `apply(T) → R` | transformer | `Livre::getTitre` |
| `Consumer<T>` | `accept(T)` | agir | `System.out::println` |
| `Supplier<T>` | `get() → T` | fabriquer | `ArrayList::new` |

## Le pipeline d'un stream

<figure>
<svg viewBox="0 0 640 150" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<rect x="10" y="85" width="620" height="16" rx="8" fill="#d8dee6"/>
<g text-anchor="middle">
<rect x="15" y="30" width="105" height="44" rx="6" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="67" y="50" font-weight="bold">source</text><text x="67" y="66" font-size="10.5">livres.stream()</text>
<rect x="140" y="30" width="110" height="44" rx="6" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="195" y="50" font-weight="bold">filter</text><text x="195" y="66" font-size="10.5">annee &gt; 2000</text>
<rect x="270" y="30" width="110" height="44" rx="6" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="325" y="50" font-weight="bold">map</text><text x="325" y="66" font-size="10.5">Livre::getTitre</text>
<rect x="400" y="30" width="100" height="44" rx="6" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="450" y="50" font-weight="bold">sorted</text><text x="450" y="66" font-size="10.5">ordre alpha</text>
<rect x="520" y="30" width="110" height="44" rx="6" fill="#f1faf3" stroke="#2e9b4f" stroke-width="2"/><text x="575" y="50" font-weight="bold">toList()</text><text x="575" y="66" font-size="10.5">résultat</text>
<g font-size="10.5" fill="#555"><text x="67" y="125">5 livres</text><text x="195" y="125">reste 3 livres</text><text x="325" y="125">3 titres (String)</text><text x="450" y="125">3 titres triés</text><text x="575" y="125">List&lt;String&gt;</text></g></g>
<text x="320" y="18" text-anchor="middle" font-size="11" fill="#555">opérations intermédiaires (paresseuses)  →  opération terminale (déclenche tout)</text>
</svg>
<figcaption>Figure 4.1 — Un stream : une source, des postes intermédiaires, une opération terminale.</figcaption>
</figure>

```java
List<String> titresRecents = livres.stream()
        .filter(l -> l.getAnnee() > 2000)
        .map(Livre::getTitre)
        .sorted()
        .toList();                                   // Java 16 ; avant : collect(Collectors.toList())

Map<String, Long> parGenre = livres.stream()
        .collect(Collectors.groupingBy(Livre::getGenre, Collectors.counting()));

double moyenne = livres.stream().mapToInt(Livre::getAnnee).average().orElse(0);
boolean auMoinsUnZola = livres.stream().anyMatch(l -> l.getAuteur().equals("Zola"));
```

Rien ne se passe tant que l'opération **terminale** (`toList`, `collect`, `count`, `forEach`…) n'est pas appelée. Un stream ne sert **qu'une fois**.

## Optional : en finir avec null

```java
Optional<Livre> trouve = livres.stream().filter(l -> l.getIsbn().equals(isbn)).findFirst();

String titre = trouve.map(Livre::getTitre).orElse("inconnu");
trouve.ifPresent(l -> System.out.println("Trouvé : " + l.getTitre()));
Livre l = trouve.orElseThrow(() -> new LivreIntrouvableException(isbn));
```

<div class="box piege" markdown="1">
Piège : `optional.get()` sans vérification

`get()` sur un `Optional` vide lève une exception, ce qui revient au problème du `null`. Utilisez plutôt `orElse`, `orElseThrow`, `map` ou `ifPresent`. Et n'utilisez pas `Optional` pour les champs d'une classe : il est fait pour les **valeurs de retour**.
</div>

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

Avec Panache, `Livre.findByIdOptional(id)` renvoie un `Optional`, et `Livre.streamAll()` renvoie un stream. Les ressources REST enchaînent souvent `stream().map(LivreDto::depuis).toList()` pour convertir des entités en objets de réponse.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Interroger le catalogue

Ajoutez à `Bibliotheque` :

```java
public List<Livre> parutsApres(int annee) {
    return catalogue.values().stream().filter(l -> l.getAnnee() > annee).toList();
}
public Optional<Livre> plusAncien() {
    return catalogue.values().stream().min(Comparator.comparingInt(Livre::getAnnee));
}
public Map<String, List<String>> titresParAuteur() {
    return catalogue.values().stream().collect(Collectors.groupingBy(
            Livre::getAuteur, TreeMap::new,
            Collectors.mapping(Livre::getTitre, Collectors.toList())));
}
```
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Renvoyez, en majuscules et triés, les titres des livres d'un genre donné. *Sortie attendue pour « roman » avec Nana et Germinal :* `[GERMINAL, NANA]`.
2. ★★ Calculez le nombre de livres par décennie (`1990 → 3`, `2000 → 5`…) dans une `TreeMap<Integer, Long>`. *Sortie attendue pour des livres de 1885, 1880 et 2004 :* `{1880=2, 2000=1}`.
3. ★★★ À partir d'une `Map<Long, Membre>`, écrivez `String emailDe(long id)`, qui renvoie l'email du membre ou `"inconnu"`, sans aucun `if` ni `null` (indice : `Optional.ofNullable`). Un membre peut aussi ne pas avoir d'email (champ `null`).
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Le tableau de bord

À partir d'une liste d'emprunts `Emprunt(isbn, idMembre, dateDebut, dateRetour)` (où `dateRetour` est `null` si le livre n'est pas rendu), affichez :

- le nombre d'emprunts en cours ;
- les 3 livres les plus empruntés ;
- le membre le plus actif ;
- la durée moyenne d'un emprunt rendu, en jours (`ChronoUnit.DAYS.between`).

Une seule boucle `for` est autorisée : celle de l'affichage final.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une lambda implémente une interface fonctionnelle (une seule méthode abstraite).
- Un stream = source → opérations intermédiaires (paresseuses) → une opération terminale. Il ne sert qu'une fois.
- `groupingBy` regroupe, `counting` compte, `mapping` transforme les éléments de chaque groupe.
- `Optional` se consomme avec `map`, `orElse`, `orElseThrow`, jamais avec un `get()` aveugle.
</div>

# Annotations et réflexion {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- créer une annotation et choisir sa rétention et sa cible ;
- lire les champs, les méthodes et les annotations d'une classe par réflexion ;
- écrire un mini-validateur et un mini-conteneur d'injection ;
- comprendre comment Java EE et Quarkus exploitent vos annotations.
</div>

<div class="box clair" markdown="1">
En clair

Une **annotation** est une **étiquette** collée sur une classe, un champ ou une méthode (`@Override`, `@Inject`, `@Path`). Seule, elle ne fait rien. La **réflexion** est la capacité d'un programme à **s'inspecter lui-même** pendant qu'il tourne : « quels champs a cette classe ? quelles étiquettes portent-ils ? ». Les frameworks combinent les deux : ils lisent vos étiquettes et agissent en conséquence.
</div>

## Créer une annotation

```java
import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)   // garder l'étiquette pendant l'exécution
@Target(ElementType.FIELD)            // ne se colle que sur des champs
public @interface Obligatoire { }

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Longueur {
    int max();                         // un « attribut » de l'annotation
}
```

`@Retention(RUNTIME)` est indispensable si on veut lire l'annotation par réflexion. Sans elle, l'étiquette disparaît après la compilation.

## Lire les étiquettes par réflexion

<figure>
<svg viewBox="0 0 620 170" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<rect x="10" y="20" width="190" height="125" rx="6" fill="#fff" stroke="#0f3a5f" stroke-width="2"/>
<text x="105" y="42" text-anchor="middle" font-weight="bold">class Membre</text>
<text x="22" y="70" fill="#c26a00">@Obligatoire</text><text x="22" y="86">String nom;</text>
<text x="22" y="112" fill="#c26a00">@Longueur(max = 50)</text><text x="22" y="128">String email;</text>
<rect x="250" y="50" width="130" height="60" rx="6" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/>
<text x="315" y="75" text-anchor="middle" font-weight="bold">Class&lt;Membre&gt;</text><text x="315" y="93" text-anchor="middle" font-size="10.5">getDeclaredFields()</text>
<rect x="430" y="40" width="180" height="80" rx="6" fill="#f1faf3" stroke="#2e9b4f" stroke-width="2"/>
<text x="520" y="62" text-anchor="middle" font-weight="bold">Validateur</text>
<text x="520" y="82" text-anchor="middle" font-size="10.5">pour chaque champ :</text>
<text x="520" y="97" text-anchor="middle" font-size="10.5">isAnnotationPresent(…)</text><text x="520" y="112" text-anchor="middle" font-size="10.5">field.get(objet)</text>
<g stroke="#555" stroke-width="2" fill="#555"><line x1="200" y1="80" x2="245" y2="80"/><polygon points="250,80 240,75 240,85"/><line x1="380" y1="80" x2="425" y2="80"/><polygon points="430,80 420,75 420,85"/></g>
<text x="225" y="160" font-size="11" fill="#555" text-anchor="middle">membre.getClass()</text>
</svg>
<figcaption>Figure 5.1 — Le code ne connaît pas Membre à l'avance : il découvre ses champs et ses étiquettes à l'exécution.</figcaption>
</figure>

```java
public static List<String> valider(Object objet) throws IllegalAccessException {
    List<String> erreurs = new ArrayList<>();
    for (Field champ : objet.getClass().getDeclaredFields()) {
        champ.setAccessible(true);                       // autoriser la lecture d'un champ privé
        Object valeur = champ.get(objet);
        if (champ.isAnnotationPresent(Obligatoire.class) && valeur == null) {
            erreurs.add(champ.getName() + " est obligatoire");
        }
        Longueur lg = champ.getAnnotation(Longueur.class);
        if (lg != null && valeur instanceof String s && s.length() > lg.max()) {
            erreurs.add(champ.getName() + " dépasse " + lg.max() + " caractères");
        }
    }
    return erreurs;
}
```

La réflexion permet aussi de lister les méthodes (`getDeclaredMethods()`), de les appeler (`method.invoke(objet)`) et de créer des objets (`getDeclaredConstructor().newInstance()`).

<div class="box piege" markdown="1">
Piège : abuser de la réflexion

La réflexion est **lente**, contourne le contrôle du compilateur (une faute de frappe dans un nom de champ ne se voit qu'à l'exécution) et casse l'encapsulation. Elle est faite pour écrire des **frameworks**, pas pour le code métier de tous les jours.
</div>

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

Tout Java EE fonctionne ainsi : `@Path`, `@Inject`, `@Entity`, `@NotBlank`… Le serveur lit ces étiquettes par réflexion **au démarrage**. Quarkus a fait un choix différent : il lit les annotations **à la compilation** (au moment du *build*) et génère du code à l'avance. C'est pour cela qu'il démarre en une fraction de seconde et qu'il déconseille, par exemple, l'injection dans les champs `private`.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Un mini Bean Validation

1. Créez `@Obligatoire` et `@Longueur(max)`.
2. Annotez les champs de `Membre` (`nom` obligatoire, `email` de 50 caractères au plus).
3. Écrivez `Validateur.valider(Object)` comme ci-dessus.
4. Testez avec un membre valide, puis avec un membre sans nom et un email trop long.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Ajoutez une annotation `@Min(int valeur)` pour les champs `int`, et gérez-la dans le validateur. *Sortie attendue pour `@Min(valeur = 18) int age = 12` :* `[age doit être ≥ 18]`.
2. ★★ Écrivez `void decrire(Class<?> c)`, qui affiche le nom de la classe, ses champs (avec leur type) et ses méthodes.
3. ★★★ Créez une annotation `@Commande(String nom)` à placer sur des méthodes, puis une classe `Console` avec trois méthodes annotées. Écrivez `executer(Object cible, String nom)`, qui trouve et appelle la méthode portant `@Commande(nom)`.
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★★ — Votre propre conteneur d'injection

Pour démystifier CDI, créez une annotation `@Injecter` à placer sur des champs, et une classe `Conteneur` avec une méthode `<T> T obtenir(Class<T> type)` qui :

1. crée une instance de `type` avec son constructeur sans argument ;
2. pour chaque champ annoté `@Injecter`, obtient récursivement une instance du type du champ et l'affecte au champ ;
3. garde chaque instance dans une `Map<Class<?>, Object>`, pour toujours renvoyer la même : c'est l'équivalent d'`@ApplicationScoped`.

Testez avec `ServiceEmprunt`, qui reçoit un `DepotLivres` par `@Injecter`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une annotation est une étiquette : elle ne fait rien tant que personne ne la lit.
- `@Retention(RUNTIME)` est nécessaire pour la lire par réflexion.
- La réflexion (`getDeclaredFields`, `getAnnotation`, `invoke`) est l'outil des frameworks, pas du code métier.
- Java EE lit les annotations au démarrage ; Quarkus les traite dès la compilation.
</div>

<h1 class="part">Modern Core Java Features<br><span style="font-size:14pt;color:#555">Java 17 · aperçu de Java 21</span></h1>
<p class="part-intro">Java a beaucoup évolué depuis Java 8 : moins de code répétitif grâce aux records, des hiérarchies de types maîtrisées et un switch puissant, et les bases de la programmation concurrente. Des encadrés « Aperçu Java 21 » montrent ce que la version LTS suivante ajoute : le switch sur les types et les threads virtuels.</p>

# Les records {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- déclarer un record et savoir ce que le compilateur génère ;
- valider les données dans un constructeur compact ;
- « modifier » un objet immuable en créant une copie ;
- savoir quand utiliser un record (DTO) et quand l'éviter (entité JPA).
</div>

<div class="box clair" markdown="1">
En clair

Un **record** est une classe **porteuse de données**, écrite en une ligne. Vous donnez la liste des champs, et Java écrit pour vous le constructeur, les accesseurs, `equals`, `hashCode` et `toString`. Ses champs ne peuvent pas changer : c'est une fiche remplie une fois pour toutes.
</div>

```java
public record LivreDto(String isbn, String titre, String auteur, int annee) { }

LivreDto d = new LivreDto("978-2070360024", "L'Étranger", "Camus", 1942);
d.titre();                    // accesseur : titre(), pas getTitre()
System.out.println(d);        // LivreDto[isbn=978-2070360024, titre=L'Étranger, ...]
d.equals(new LivreDto("978-2070360024", "L'Étranger", "Camus", 1942));   // true
```

<figure>
<svg viewBox="0 0 620 175" xmlns="http://www.w3.org/2000/svg" font-family="Consolas, monospace" font-size="11.5">
<rect x="10" y="55" width="230" height="56" rx="6" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/>
<text x="125" y="80" text-anchor="middle">record Point(int x,</text><text x="125" y="97" text-anchor="middle">int y) { }</text>
<g stroke="#555" stroke-width="2" fill="#555"><line x1="245" y1="83" x2="300" y2="83"/><polygon points="305,83 295,78 295,88"/></g>
<text x="272" y="72" font-family="Segoe UI" font-size="10.5" fill="#555" text-anchor="middle">compilateur</text>
<rect x="310" y="8" width="300" height="160" rx="6" fill="#f4f5f7" stroke="#8a96a3" stroke-dasharray="5 3"/>
<g fill="#333"><text x="322" y="30">private final int x, y;</text><text x="322" y="52">Point(int x, int y) {…}</text><text x="322" y="74">int x() / int y()</text><text x="322" y="96">boolean equals(Object o)</text><text x="322" y="118">int hashCode()</text><text x="322" y="140">String toString()</text></g>
<text x="460" y="161" font-family="Segoe UI" font-size="10.5" fill="#555" text-anchor="middle">tout cela, généré pour vous</text>
</svg>
<figcaption>Figure 6.1 — Une ligne de record remplace une quarantaine de lignes de classe classique.</figcaption>
</figure>

## Valider avec le constructeur compact

```java
public record Emprunt(String isbn, long idMembre, LocalDate debut, LocalDate finPrevue) {
    public Emprunt {                                   // pas de parenthèses : constructeur compact
        Objects.requireNonNull(isbn, "isbn obligatoire");
        if (finPrevue.isBefore(debut)) throw new IllegalArgumentException("fin avant début");
    }
    public static Emprunt de(String isbn, long idMembre, int jours) {   // fabrique statique
        LocalDate auj = LocalDate.now();
        return new Emprunt(isbn, idMembre, auj, auj.plusDays(jours));
    }
    public boolean estEnRetard(LocalDate date) { return date.isAfter(finPrevue); }
}
```

Un record **peut** avoir des méthodes, des méthodes statiques et implémenter des interfaces. Il **ne peut pas** hériter d'une autre classe, ni avoir de champs d'instance en plus de ceux déclarés. Pour « modifier » un record, on en crée un nouveau.

<div class="box piege" markdown="1">
Piège : « immuable » ne veut pas dire « profondément immuable »

`record Panier(List<String> isbns)` empêche de remplacer la liste, mais pas de faire `panier.isbns().add(...)`. Faites une copie dans le constructeur compact : `isbns = List.copyOf(isbns);`.
</div>

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

Les records sont parfaits pour les **DTO** (les objets échangés en JSON par l'API REST) : Quarkus les sérialise directement. En revanche, une **entité JPA** ne peut pas être un record, car Hibernate a besoin d'un constructeur sans argument et de champs modifiables.
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Des DTO pour la bibliothèque

1. Créez le record `LivreDto` et une méthode statique `LivreDto.depuis(Livre l)`.
2. Créez le record `Emprunt` avec son constructeur compact et testez qu'un emprunt dont la fin précède le début est refusé.
3. Mettez deux `LivreDto` identiques dans un `HashSet` : il n'en reste qu'un, car `equals` et `hashCode` sont générés.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Créez `record Point(double x, double y)` avec une méthode `distance(Point autre)` et une constante `ORIGINE`. *Sortie attendue :* `new Point(3, 4).distance(Point.ORIGINE)` → `5.0`.
2. ★★ Créez `record Isbn(String valeur)`, dont le constructeur compact retire les tirets et les espaces, puis vérifie qu'il reste 13 chiffres. *Sortie attendue :* `new Isbn("978-2-07-036002-4").valeur()` → `9782070360024`.
3. ★ Ajoutez à `LivreDto` une méthode `avecTitre(String nouveau)`, qui renvoie une copie avec un autre titre.
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Le relevé de compte d'un membre

Avec les records `Membre(long id, String nom)`, `Emprunt(...)` (ci-dessus) et `Releve(Membre membre, List<Emprunt> enCours, double penalites)`, écrivez une méthode `Releve releve(Membre m, List<Emprunt> tous, LocalDate aujourdhui)`. Elle garde les emprunts du membre et calcule 0,50 € par jour de retard. Le constructeur compact de `Releve` doit copier la liste avec `List.copyOf` et refuser des pénalités négatives.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un record déclare ses données en une ligne ; constructeur, accesseurs, `equals`, `hashCode` et `toString` sont générés.
- Le constructeur compact sert à valider et à normaliser.
- Un record est immuable (mais pensez à `List.copyOf` pour les listes).
- Record = DTO idéal ; pas pour une entité JPA.
</div>

# Classes scellées et pattern matching {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- utiliser `instanceof` avec motif ;
- fermer une hiérarchie de types avec `sealed` et `permits` ;
- traiter chaque type d'une hiérarchie sans en oublier un seul ;
- savoir ce que Java 21 ajoute : le switch sur les types.
</div>

<div class="box clair" markdown="1">
En clair

Une **classe scellée** (`sealed`) donne la **liste fermée** de ses sous-types : « un Document est un Livre, un Dvd ou un Magazine, et rien d'autre ». Le **pattern matching** permet de demander en une seule fois « de quel type est cet objet ? » et « donne-le-moi sous ce type ».
</div>

## Étape 1 : instanceof avec motif (Java 16)

```java
// avant
if (doc instanceof Livre) {
    Livre l = (Livre) doc;
    System.out.println(l.titre());
}
// maintenant : test + conversion + variable en une fois
if (doc instanceof Livre l) {
    System.out.println(l.titre());
}
// la variable est utilisable dans la suite de la condition
if (doc instanceof Livre l && l.pages() > 500) { /* gros livre */ }
```

## Étape 2 : une hiérarchie scellée (Java 17)

```java
public sealed interface Document permits Livre, Dvd, Magazine {
    String titre();
}

public record Livre(String titre, int pages) implements Document { }
public record Dvd(String titre, int minutes) implements Document { }
public record Magazine(String titre, int numero) implements Document { }
```

Une sous-classe directe d'un type scellé doit être `final`, `sealed` ou `non-sealed`. Les records sont automatiquement `final`. Ici, l'accesseur `titre()` généré par chaque record suffit à remplir le contrat de l'interface.

<figure>
<svg viewBox="0 0 620 200" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<rect x="215" y="10" width="190" height="48" rx="6" fill="#f6f1fb" stroke="#7b4bb3" stroke-width="2.5"/>
<text x="310" y="30" text-anchor="middle" font-style="italic" fill="#5d3192">sealed interface</text><text x="310" y="48" text-anchor="middle" font-weight="bold">Document</text>
<g fill="#fff" stroke="#0f3a5f" stroke-width="2"><rect x="40" y="120" width="150" height="40" rx="6"/><rect x="235" y="120" width="150" height="40" rx="6"/><rect x="430" y="120" width="150" height="40" rx="6"/></g>
<g text-anchor="middle" font-weight="bold"><text x="115" y="145">Livre</text><text x="310" y="145">Dvd</text><text x="505" y="145">Magazine</text></g>
<g stroke="#7b4bb3" stroke-width="2"><line x1="115" y1="120" x2="270" y2="58"/><line x1="310" y1="120" x2="310" y2="58"/><line x1="505" y1="120" x2="350" y2="58"/></g>
<rect x="225" y="170" width="170" height="26" rx="5" fill="#fff3f0" stroke="#d9472b" stroke-dasharray="5 3"/><text x="310" y="188" text-anchor="middle" fill="#b3341b">Cassette ✗ interdit</text>
<text x="430" y="62" font-size="11" fill="#555">permits = liste fermée</text>
</svg>
<figcaption>Figure 7.1 — Personne ne peut ajouter un quatrième type sans modifier la déclaration.</figcaption>
</figure>

## Étape 3 : traiter chaque type sans en oublier

En Java 17, deux façons de faire coexistent.

**Façon A : une chaîne de `instanceof`.** C'est simple et pratique pour un traitement ponctuel :

```java
static String decrire(Document doc) {
    if (doc instanceof Livre l)    return "Livre de " + l.pages() + " pages";
    if (doc instanceof Dvd d)      return "DVD de " + d.minutes() + " min";
    if (doc instanceof Magazine m) return "Magazine n° " + m.numero();
    throw new IllegalStateException("type non géré : " + doc);
}
```

**Façon B : une méthode abstraite dans l'interface scellée.** Chaque type **doit** fournir sa version, sinon le code ne compile pas :

```java
public sealed interface Document permits Livre, Dvd, Magazine {
    String titre();
    double tarifJournalier();                 // chaque type DOIT l'implémenter
}

public record Livre(String titre, int pages) implements Document {
    public double tarifJournalier() { return pages > 500 ? 0.10 : 0.20; }
}
public record Dvd(String titre, int minutes) implements Document {
    public double tarifJournalier() { return 1.00; }
}
public record Magazine(String titre, int numero) implements Document {
    public double tarifJournalier() { return 0.05; }
}
```

| | Façon A (`instanceof`) | Façon B (méthode abstraite) |
|---|---|---|
| Où vit le code ? | dans une méthode extérieure | dans chaque type |
| Un type oublié ? | détecté seulement **à l'exécution** (exception) | détecté **à la compilation** |
| Idéal pour | un affichage, une conversion ponctuelle | une règle métier qui doit couvrir tous les cas |

<div class="box piege" markdown="1">
Piège : la chaîne de `instanceof` qui oublie un cas

Si l'on ajoute `BandeDessinee` dans `permits`, une chaîne de `instanceof` **compile toujours** : l'oubli n'apparaît qu'à l'exécution, avec l'exception de la dernière ligne. Pour une règle qui doit traiter **tous** les types (un tarif, une pénalité), préférez la façon B : le compilateur vous signale le cas manquant.
</div>

<div class="box clair" markdown="1">
Aperçu Java 21 : le switch sur les types

À partir de Java 21, le switch sait tester des types, avec des gardes `when` et des motifs de records qui « déballent » les composants. Sur un type scellé, il est **vérifié exhaustif à la compilation**, sans méthode abstraite :

```java
static double tarifJournalier(Document doc) {    // Java 21 uniquement
    return switch (doc) {
        case Livre l when l.pages() > 500 -> 0.10;
        case Livre l                      -> 0.20;
        case Dvd d                        -> 1.00;
        case Magazine(String t, int n)    -> 0.05;
    };
}
```

En Java 17, cette syntaxe n'existe qu'en **préversion** (option `--enable-preview`) : ne l'utilisez pas dans un projet réel en Java 17.
</div>

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

On s'en sert pour modéliser des résultats métier (`sealed interface Resultat permits Succes, Echec`) qu'une ressource REST transforme en réponse HTTP : 200 pour un succès, 409 pour un conflit, 404 si l'élément est introuvable.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Les tarifs des documents

1. Déclarez la hiérarchie scellée `Document` avec la méthode abstraite `tarifJournalier()` (façon B).
2. Écrivez `decrire(Document)` avec une chaîne de `instanceof` (façon A).
3. Ajoutez `record BandeDessinee(String titre, int planches)` à `permits` et faites-le implémenter `Document`. Compilez : lisez l'erreur qui réclame `tarifJournalier()`, puis ajoutez-la (0,15 €).
4. Appelez `decrire` sur une bande dessinée : le code compilait, mais il lève une exception à l'exécution. Ajoutez le cas manquant. Quelle façon vous a protégé ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Réécrivez avec `instanceof` à motif : `if (o instanceof String) { String s = (String) o; if (s.length() > 3) ... }`.
2. ★★ Créez `sealed interface Forme permits Cercle, Rectangle, Triangle` (des records), avec une méthode abstraite `double aire()`. *Sorties attendues :* `new Rectangle(2, 3).aire()` → `6.0`, `new Triangle(4, 5).aire()` → `10.0`.
3. ★★★ Créez `sealed interface Resultat<T> permits Succes, Echec`, avec `record Succes<T>(T valeur)` et `record Echec<T>(String raison)`, puis une méthode `afficher` qui écrit « OK : … » ou « Erreur : … ». *Sorties attendues :* `OK : 42` et `Erreur : ISBN inconnu`.
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — Le journal des événements

Modélisez `sealed interface Evenement permits Emprunte, Rendu, RetardConstate`, avec des records (isbn, idMembre, date, et un nombre de jours pour le retard). L'interface déclare une méthode abstraite `String ligne()`. À partir d'une `List<Evenement>`, produisez :

- un journal lisible, avec une ligne par événement ;
- la somme des pénalités (0,50 € par jour de retard) ;
- la liste des ISBN encore empruntés : emprunté sans retour ultérieur.
</div>

<div class="box retenir" markdown="1">
À retenir

- `instanceof Livre l` teste et convertit en une fois.
- `sealed ... permits` fixe la liste complète des sous-types.
- En Java 17, une **méthode abstraite** dans l'interface scellée garantit qu'aucun type n'est oublié ; une chaîne de `instanceof` ne le garantit pas.
- Java 21 ajoutera le switch sur les types, vérifié exhaustif par le compilateur.
</div>

# Concurrence et threads virtuels {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer des threads et éviter une « race condition » ;
- confier des tâches à un `ExecutorService` et récupérer les résultats avec `Future` ;
- dimensionner un pool de threads selon que les tâches calculent ou attendent ;
- comprendre ce que les threads virtuels de Java 21 changeront.
</div>

<div class="box clair" markdown="1">
En clair

Un **thread** est un ouvrier qui exécute une tâche. Plusieurs ouvriers peuvent travailler en même temps : pendant que l'un attend une réponse de la base de données, un autre peut avancer. Mais les ouvriers coûtent cher (ce sont de vrais threads du système d'exploitation), et deux ouvriers qui écrivent sur la même feuille en même temps produisent un résultat faux.
</div>

## Thread et Runnable

```java
Runnable tache = () -> System.out.println("Je tourne dans " + Thread.currentThread().getName());
Thread t = new Thread(tache, "ouvrier-1");   // un ouvrier, avec sa tâche et son nom
t.start();                                    // il commence à travailler EN PARALLÈLE du main
t.join();                                     // le main attend qu'il ait fini
```

`start()` lance le thread et rend la main tout de suite. Appeler `run()` exécuterait la tâche dans le thread courant, sans aucun parallélisme : c'est une erreur classique.

## La « race condition »

Deux threads qui modifient la même variable se marchent sur les pieds :

```java
int[] compteur = {0};
Runnable incrementer = () -> { for (int i = 0; i < 10_000; i++) compteur[0]++; };
Thread a = new Thread(incrementer), b = new Thread(incrementer);
a.start(); b.start(); a.join(); b.join();
System.out.println(compteur[0]);     // rarement 20000 : des incréments se perdent
```

`compteur[0]++` se fait en trois temps : **lire** la valeur, **ajouter** 1, **écrire** le résultat. Si A et B lisent tous les deux 41, ils écrivent tous les deux 42 : un incrément est perdu. Les remèdes : `AtomicInteger` (`incrementAndGet()`), un bloc `synchronized`, ou des collections faites pour cela (`ConcurrentHashMap`).

## ExecutorService et Future

Plutôt que de gérer les threads à la main, on confie des tâches à un **ExecutorService**, une équipe d'ouvriers qui se partagent le travail :

```java
ExecutorService equipe = Executors.newFixedThreadPool(4);           // 4 ouvriers
Future<Integer> futur = equipe.submit(() -> calculerQuelqueChose()); // Callable : renvoie une valeur
// ... le main continue son travail ...
Integer resultat = futur.get();        // attend le résultat si nécessaire
equipe.shutdown();                     // plus de nouvelles tâches ; l'équipe finit puis s'arrête
equipe.awaitTermination(1, TimeUnit.MINUTES);   // attendre la fin de tout le travail
```

| Terme | En clair |
|---|---|
| `Runnable` | une tâche qui ne renvoie rien |
| `Callable<T>` | une tâche qui renvoie un `T` (et peut lever une exception) |
| `Future<T>` | un « ticket de retrait » pour le résultat à venir |
| `ExecutorService` | une équipe de threads qui exécute les tâches qu'on lui confie |

<div class="box piege" markdown="1">
Piège : oublier `shutdown()`

Les threads d'un `ExecutorService` attendent de nouvelles tâches indéfiniment. Sans `shutdown()`, votre `main` se termine… mais le programme ne s'arrête jamais. Appelez toujours `shutdown()`, idéalement dans un bloc `finally`.
</div>

## Combien d'ouvriers dans l'équipe ?

Tout dépend de ce que font les tâches :

- des tâches qui **calculent** occupent un cœur du processeur : au-delà du nombre de cœurs (`Runtime.getRuntime().availableProcessors()`), ajouter des threads ne sert à rien ;
- des tâches qui **attendent** (base de données, service distant) laissent le processeur libre : on peut avoir beaucoup plus de threads que de cœurs. Par exemple, 500 tâches de 100 ms d'attente durent environ 5 s avec 10 threads, 1 s avec 50 threads, et 0,1 s avec 500 threads.

On ne peut pourtant pas créer des centaines de milliers de threads classiques : chacun réserve de la mémoire (environ 1 Mo de pile) et coûte cher à créer. C'est **la** limite que les threads virtuels de Java 21 font sauter.

<div class="box clair" markdown="1">
Aperçu Java 21 : les threads virtuels (Project Loom)

Un **thread virtuel** est un ouvrier « léger », géré par Java lui-même : quand il attend, il libère sa place sur un vrai thread pour un autre. On peut en lancer des **millions**.

<figure>
<svg viewBox="0 0 640 215" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<text x="150" y="18" text-anchor="middle" font-weight="bold">Threads de plateforme (Java 17)</text>
<text x="480" y="18" text-anchor="middle" font-weight="bold">Threads virtuels (Java 21)</text>
<g fill="#fbf8ee" stroke="#c79a12" stroke-width="1.5"><rect x="30" y="35" width="240" height="22" rx="4"/><rect x="30" y="65" width="240" height="22" rx="4"/><rect x="30" y="95" width="240" height="22" rx="4"/></g>
<g font-size="11"><text x="40" y="50">tâche 1 : calcul ▮ attente BD ░░░░░░░░</text><text x="40" y="80">tâche 2 : calcul ▮ attente HTTP ░░░░░░</text><text x="40" y="110">tâche 3 : calcul ▮ attente BD ░░░░░░░░</text></g>
<g fill="#d8dee6" stroke="#555"><rect x="30" y="140" width="240" height="26" rx="4"/></g><text x="150" y="157" text-anchor="middle" font-size="11">1 thread OS bloqué par tâche</text>
<text x="150" y="195" text-anchor="middle" font-size="11" fill="#b3341b">≈ quelques milliers au maximum</text>
<g fill="#eef6ff" stroke="#2f7ed8" stroke-width="1.2">
<rect x="360" y="35" width="36" height="20" rx="4"/><rect x="402" y="35" width="36" height="20" rx="4"/><rect x="444" y="35" width="36" height="20" rx="4"/><rect x="486" y="35" width="36" height="20" rx="4"/><rect x="528" y="35" width="36" height="20" rx="4"/><rect x="570" y="35" width="36" height="20" rx="4"/>
<rect x="360" y="62" width="36" height="20" rx="4"/><rect x="402" y="62" width="36" height="20" rx="4"/><rect x="444" y="62" width="36" height="20" rx="4"/><rect x="486" y="62" width="36" height="20" rx="4"/><rect x="528" y="62" width="36" height="20" rx="4"/><rect x="570" y="62" width="36" height="20" rx="4"/></g>
<text x="483" y="102" text-anchor="middle" font-size="11">des milliers de threads virtuels (VT)</text>
<g stroke="#2f7ed8" stroke-width="1.5" fill="none"><path d="M420 108 L400 135"/><path d="M483 108 L483 135"/><path d="M546 108 L566 135"/></g>
<g fill="#d8dee6" stroke="#555"><rect x="360" y="140" width="76" height="26" rx="4"/><rect x="445" y="140" width="76" height="26" rx="4"/><rect x="530" y="140" width="76" height="26" rx="4"/></g>
<g font-size="10.5" text-anchor="middle"><text x="398" y="157">porteur</text><text x="483" y="157">porteur</text><text x="568" y="157">porteur</text></g>
<text x="483" y="185" text-anchor="middle" font-size="11">un VT qui attend est « décroché » :</text>
<text x="483" y="200" text-anchor="middle" font-size="11" fill="#1f7a3b">son porteur sert aussitôt un autre VT</text>
</svg>
<figcaption>Figure 8.1 — Quelques vrais threads « porteurs » font tourner un très grand nombre de threads virtuels.</figcaption>
</figure>

Le passage est simple : on remplace le pool fixe par un executor qui crée un thread virtuel par tâche.

```java
// Java 21 uniquement
try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
    for (int i = 0; i < 10_000; i++) {
        int n = i;
        ex.submit(() -> { Thread.sleep(1000); return n; });
    }
}   // en Java 21, close() attend la fin de toutes les tâches
```

10 000 tâches qui attendent chacune une seconde se terminent en environ une seconde au total. Ce qu'il faut savoir avant de les adopter :

- on ne met **pas** les threads virtuels en pool : un par tâche ;
- ils accélèrent les tâches qui **attendent**, pas les calculs purs ;
- ils ne multiplient pas les ressources derrière : 10 000 threads virtuels devant une base qui accepte 20 connexions feront la queue devant le pool de connexions.
</div>

<div class="box clair" markdown="1">
Et dans Java EE / Quarkus ?

En Java 17, Quarkus gère lui-même ses pools de threads : une méthode REST qui fait des requêtes JPA s'exécute sur un thread « worker » sans que vous ayez à créer d'`ExecutorService`. Avec Java 21, l'annotation `@RunOnVirtualThread` permet de la faire tourner sur un thread virtuel.
</div>

<div class="box tp" markdown="1">
TP guidé 8 — Mesurer l'effet de la taille de l'équipe

1. Écrivez une méthode `tache(int n)` qui attend 100 ms (`Thread.sleep(100)`) puis renvoie `n`.
2. Exécutez 500 tâches avec `Executors.newFixedThreadPool(10)`, puis avec 50, puis avec 500 threads. Mesurez chaque durée avec `System.nanoTime()` (pensez à `shutdown()` et `awaitTermination`).
3. Remplacez l'attente par un calcul lourd (une boucle sur 50 millions d'itérations) et recommencez avec 4, puis 50 threads. Que constatez-vous ?
4. *Bonus, si vous avez un JDK 21 :* remplacez le pool par `Executors.newVirtualThreadPerTaskExecutor()` avec 10 000 tâches.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Lancez un thread nommé `"bonjour"` qui affiche son propre nom. *Sortie attendue :* `Je suis bonjour`.
2. ★★ Lancez 4 threads qui incrémentent chacun 100 000 fois un compteur partagé. Comparez un `int` (dans un tableau d'une case) et un `AtomicInteger`. *Sortie attendue avec `AtomicInteger` :* `400000`.
3. ★★ Avec un pool de 8 threads et `submit`, récupérez les résultats (`Future<Integer>`) de 1 000 tâches qui renvoient chacune leur numéro (1 à 1 000), et faites-en la somme. *Sortie attendue :* `500500`.
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — La recherche chez les bibliothèques partenaires

Cinq bibliothèques partenaires répondent à la question « avez-vous cet ISBN ? » avec un délai aléatoire de 100 à 800 ms (simulé par `Thread.sleep`). L'une d'elles échoue parfois (exception). Pour une liste de 20 ISBN, interrogez **toutes** les bibliothèques en parallèle avec un pool de threads, puis affichez pour chaque ISBN la liste des bibliothèques qui l'ont. Ignorez les échecs, mais comptez-les. La durée totale doit rester sous la seconde : combien de threads faut-il ?
</div>

<div class="box retenir" markdown="1">
À retenir

- `start()` lance un thread en parallèle ; `join()` attend sa fin.
- Une variable partagée entre threads doit être protégée (`AtomicInteger`, `synchronized`, `ConcurrentHashMap`).
- Un `ExecutorService` exécute des tâches et `submit` renvoie un `Future` ; sans `shutdown()`, le programme ne s'arrête pas.
- Peu de threads pour des calculs (nombre de cœurs), beaucoup pour des attentes.
- Java 21 apportera les threads virtuels, qui lèvent la limite du nombre de threads pour les tâches qui attendent.
</div>

# Projet de synthèse : la bibliothèque complète {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- assembler toutes les notions du livre dans un seul projet Maven organisé en packages ;
- protéger les règles métier par des tests JUnit ;
- reconnaître, dans votre propre code, les pièces qu'un framework comme Quarkus fournit tout faites.
</div>

<div class="box clair" markdown="1">
En clair

Jusqu'ici, chaque TP construisait une pièce isolée. Ce chapitre les **assemble** : un vrai projet Maven, des packages bien rangés, une classe de service qui applique les règles de la bibliothèque, et une batterie de tests qui prouvent que tout marche. C'est exactement le point de départ du livre *Apprendre Quarkus*.
</div>

<figure>
<svg viewBox="0 0 640 235" xmlns="http://www.w3.org/2000/svg" font-family="Segoe UI, Arial" font-size="12">
<rect x="170" y="10" width="300" height="52" rx="6" fill="#f1faf3" stroke="#2e9b4f" stroke-width="2"/><text x="320" y="32" text-anchor="middle" font-weight="bold">service</text><text x="320" y="50" text-anchor="middle" font-size="10.5">ServiceEmprunt · exceptions · PolitiqueRetard</text>
<rect x="10" y="120" width="190" height="52" rx="6" fill="#eef6ff" stroke="#2f7ed8" stroke-width="2"/><text x="105" y="142" text-anchor="middle" font-weight="bold">domaine</text><text x="105" y="160" text-anchor="middle" font-size="10.5">Livre · Membre · Emprunt (records)</text>
<rect x="225" y="120" width="190" height="52" rx="6" fill="#fbf8ee" stroke="#c79a12" stroke-width="2"/><text x="320" y="142" text-anchor="middle" font-weight="bold">depot</text><text x="320" y="160" text-anchor="middle" font-size="10.5">Depot&lt;T, ID&gt; générique</text>
<rect x="440" y="120" width="190" height="52" rx="6" fill="#f6f1fb" stroke="#7b4bb3" stroke-width="2"/><text x="535" y="142" text-anchor="middle" font-weight="bold">validation</text><text x="535" y="160" text-anchor="middle" font-size="10.5">@Obligatoire · @Longueur · Validateur</text>
<rect x="225" y="195" width="190" height="34" rx="6" fill="#f4f5f7" stroke="#8a96a3" stroke-width="2"/><text x="320" y="216" text-anchor="middle" font-weight="bold">outils : Calendrier</text>
<g stroke="#555" stroke-width="1.8" fill="#555"><line x1="280" y1="62" x2="120" y2="118"/><line x1="320" y1="62" x2="320" y2="118"/><line x1="360" y1="62" x2="520" y2="118"/>
<polygon points="120,118 128,109 132,116"/><polygon points="320,118 315,108 325,108"/><polygon points="520,118 508,116 512,109"/></g>
<g stroke="#8a96a3" stroke-width="1.5" stroke-dasharray="4 3"><line x1="105" y1="172" x2="250" y2="200"/></g>
<text x="560" y="90" font-size="10.5" fill="#555" text-anchor="middle">→ = « utilise »</text>
</svg>
<figcaption>Figure 9.1 — Les packages du projet : le service s'appuie sur le domaine, le dépôt et la validation.</figcaption>
</figure>

| Package | Classes | Notions mobilisées (chapitre) |
|---|---|---|
| `domaine` | `Livre`, `Membre`, `Emprunt`, `Identifiable<ID>` | records (6), interfaces génériques (1, 2), dates (0) |
| `depot` | `Depot<T, ID>` | génériques, `Map`, `Optional`, streams (2, 4) |
| `validation` | `@Obligatoire`, `@Longueur`, `Validateur` | annotations et réflexion (5) |
| `service` | `ServiceEmprunt`, `PolitiqueRetard`, 2 exceptions | exceptions (3), lambdas et streams (4) |
| `outils` | `Calendrier` | `java.time`, switch-expression (0) |
| tests | `CalendrierTest`, `ServiceEmpruntTest` | JUnit 5 (0) |

Le code complet accompagne ce livre, dans le dossier `code/bibliotheque`. Il est écrit pour **Java 17** et ses 12 tests passent avec `mvn test`.

## Étape 1 — Le domaine

Les données de la bibliothèque sont des **records**. Les annotations de validation se posent directement sur leurs composants :

```java
/** Un livre du catalogue : données fixes, donc un record (chapitre 6). */
public record Livre(
        @Obligatoire String isbn,
        @Obligatoire @Longueur(max = 200) String titre,
        @Obligatoire String auteur,
        String genre,
        int annee) implements Identifiable<String> {

    @Override
    public String getId() {
        return isbn;
    }
}
```

Un emprunt ne change jamais : le rendre, c'est créer une **copie** avec une date de retour.

```java
/** Un emprunt ; retour vaut null tant que le livre n'est pas rendu. */
public record Emprunt(Long id, String isbn, long idMembre,
                      LocalDate debut, LocalDate finPrevue, LocalDate retour)
        implements Identifiable<Long> {

    public Emprunt {
        Objects.requireNonNull(isbn, "isbn obligatoire");
        Objects.requireNonNull(debut, "date de début obligatoire");
        if (finPrevue.isBefore(debut)) {
            throw new IllegalArgumentException("fin prévue avant le début");
        }
    }

    @Override
    public Long getId() {
        return id;
    }

    public boolean enCours() {
        return retour == null;
    }

    /** Retard à la date du retour, ou à « aujourdhui » si le livre n'est pas encore rendu. */
    public long joursDeRetard(LocalDate aujourdhui) {
        return Calendrier.joursDeRetard(finPrevue, enCours() ? aujourdhui : retour);
    }

    /** Un record ne change pas : on renvoie une copie marquée comme rendue. */
    public Emprunt rendu(LocalDate date) {
        return new Emprunt(id, isbn, idMembre, debut, finPrevue, date);
    }
}
```

## Étape 2 — Le dépôt et la validation

On réutilise le `Depot<T, ID>` du mini-projet 2, enrichi d'une méthode `List<T> filtrer(Predicate<T> condition)`, et le `Validateur` du TP 5. Ce dernier fonctionne aussi sur les records : leurs composants sont de simples champs privés, lisibles par réflexion.

## Étape 3 — Les règles métier

La politique de retard est une **interface fonctionnelle** : deux lambdas suffisent pour définir les deux tarifs.

```java
/** Interface fonctionnelle (chapitres 1 et 4) : une lambda suffit pour en créer une. */
@FunctionalInterface
public interface PolitiqueRetard {

    double penalite(long joursDeRetard);

    PolitiqueRetard STANDARD = jours -> jours * 0.50;
    PolitiqueRetard ETUDIANT = jours -> Math.min(jours * 0.20, 5.0);
}
```

Le service applique les règles de la bibliothèque : un livre ne peut pas être emprunté deux fois, un membre a au plus 3 emprunts en cours, un emprunt dure 21 jours.

```java
    public Emprunt emprunter(String isbn, long idMembre, LocalDate date) throws EmpruntImpossibleException {
        Livre livre = livres.trouver(isbn).orElseThrow(() -> new LivreIntrouvableException(isbn));
        if (membres.trouver(idMembre).isEmpty()) {
            throw new EmpruntImpossibleException("membre inconnu : " + idMembre);
        }
        if (!estDisponible(isbn)) {
            throw new EmpruntImpossibleException(livre.titre() + " est déjà emprunté");
        }
        if (empruntsEnCours(idMembre).size() >= MAX_EMPRUNTS) {
            throw new EmpruntImpossibleException("limite de " + MAX_EMPRUNTS + " emprunts atteinte");
        }
        Emprunt emprunt = new Emprunt(sequence.incrementAndGet(), isbn, idMembre,
                date, Calendrier.dateRetour(date, DUREE_JOURS), null);
        return emprunts.sauver(emprunt);
    }
```

Les statistiques s'écrivent en streams :

```java
    public double penalites(long idMembre, LocalDate aujourdhui) {
        return emprunts.filtrer(e -> e.idMembre() == idMembre).stream()
                .mapToDouble(e -> politique.penalite(e.joursDeRetard(aujourdhui)))
                .sum();
    }

    /** Les n titres les plus empruntés, du plus au moins populaire. */
    public List<String> plusEmpruntes(int n) {
        return emprunts.tous().stream()
                .collect(Collectors.groupingBy(Emprunt::isbn, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .map(e -> livres.trouver(e.getKey()).map(Livre::titre).orElse(e.getKey()))
                .toList();
    }
```

## Étape 4 — Les tests qui protègent les règles

```java
class ServiceEmpruntTest {

    private static final LocalDate LUNDI = LocalDate.of(2026, 12, 7);
    private ServiceEmprunt service;

    @BeforeEach
    void preparer() {                                  // exécuté avant CHAQUE test
        service = new ServiceEmprunt(PolitiqueRetard.STANDARD);
        service.ajouterLivre(new Livre("111", "Germinal", "Zola", "roman", 1885));
        service.ajouterLivre(new Livre("222", "Candide", "Voltaire", "conte", 1759));
        service.ajouterLivre(new Livre("333", "Nana", "Zola", "roman", 1880));
        service.ajouterLivre(new Livre("444", "Zadig", "Voltaire", "conte", 1747));
        service.inscrire(new Membre(1L, "Awa", "awa@exemple.fr"));
        service.inscrire(new Membre(2L, "Koffi", null));
    }

    @Test
    void unLivreEmprunteNEstPlusDisponible() throws Exception {
        Emprunt e = service.emprunter("111", 1L, LUNDI);
        assertFalse(service.estDisponible("111"));
        assertEquals(LocalDate.of(2026, 12, 28), e.finPrevue());
    }

    @Test
    void onNePeutPasEmprunterDeuxFoisLeMemeLivre() throws Exception {
        service.emprunter("111", 1L, LUNDI);
        EmpruntImpossibleException ex = assertThrows(EmpruntImpossibleException.class,
                () -> service.emprunter("111", 2L, LUNDI));
        assertEquals("Germinal est déjà emprunté", ex.getMessage());
    }

    // ... 6 autres tests : voir le code source complet
}
```

`mvn test` doit afficher `Tests run: 8, Failures: 0` pour `ServiceEmpruntTest` (et 4 de plus pour `CalendrierTest`). Désormais, avant toute modification, on relance les tests : s'ils restent verts, on n'a rien cassé.

<div class="box clair" markdown="1">
Et dans Quarkus ?

Voici ce que deviendra chaque pièce dans le livre *Apprendre Quarkus* :

| Ici, en Java pur | Dans Quarkus |
|---|---|
| `Depot<T, ID>` écrit à la main, en mémoire | `PanacheRepository<T>` (ou `PanacheEntity`), avec une vraie base PostgreSQL |
| `new ServiceEmprunt(...)` | `@ApplicationScoped` + `@Inject` : CDI crée et injecte le service |
| `@Obligatoire`, `Validateur` | `@NotBlank`, `@Size` de Bean Validation, appliqués automatiquement |
| `LivreIntrouvableException` | traduite en réponse HTTP 404 par un `ExceptionMapper` |
| records `Livre`, `Membre` | entités JPA (`@Entity`) pour la base, records pour les DTO JSON |
| `ServiceEmpruntTest` | tests `@QuarkusTest` qui appellent la vraie API REST |
</div>

<div class="box exo" markdown="1">
Défis

1. ★★ **Les retardataires.** Ajoutez `List<Emprunt> enRetard(LocalDate aujourdhui)`, qui renvoie les emprunts en cours et en retard, du plus en retard au moins en retard. Ajoutez un test.
2. ★★ **Prolonger.** Ajoutez `Emprunt prolonger(long idEmprunt, LocalDate aujourdhui)`, qui repousse la fin prévue de 7 jours (en évitant le dimanche). C'est refusé (`EmpruntImpossibleException`) si l'emprunt est rendu, en retard, ou déjà prolongé une fois. Testez les trois refus.
3. ★★★ **Le rapport.** Avec un bloc de texte, écrivez `String rapport(LocalDate aujourdhui)`, qui produit :

```text
=== Rapport du 2027-01-05 ===
Livres au catalogue : 2
Emprunts en cours   : 2
Emprunts en retard  : 1
Top 3               : Candide, Germinal
```
</div>

<div class="box retenir" markdown="1">
À retenir

- Un projet réel se découpe en packages qui ont chacun un rôle : domaine, dépôt, validation, service.
- Les règles métier vivent dans le service et sont protégées par des tests.
- Les dates, les identifiants et les dépendances (politique de retard) sont **passés en paramètre** : c'est ce qui rend le code testable.
- Chaque pièce écrite à la main ici (dépôt, validation, création des objets) est fournie toute faite par Quarkus. Vous savez maintenant ce qu'elle fait.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés ne sont qu'**une** solution possible. Si la vôtre fonctionne et reste lisible, elle est bonne.

## Chapitre 0 — L'atelier

**Exercice 1**

```java
var titre = "Germinal";
var membre = "Awa";
var retour = LocalDate.of(2026, 12, 28);
var ticket = """
        ------ TICKET D'EMPRUNT ------
        Livre  : %s
        Membre : %s
        Retour : %s
        ------------------------------
        """.formatted(titre, membre, retour);
System.out.print(ticket);
```

**Exercice 2**

```java
static int dureeMax(String type) {
    return switch (type) {
        case "livre" -> 21;
        case "dvd" -> 7;
        case "magazine" -> 14;
        default -> throw new IllegalArgumentException("type inconnu : " + type);
    };
}

@Test void dureeLivre()    { assertEquals(21, dureeMax("livre")); }
@Test void dureeInconnue() { assertThrows(IllegalArgumentException.class, () -> dureeMax("vinyle")); }
```

**Exercice 3**

```java
var format = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);
System.out.println(LocalDate.of(2026, 12, 7).format(format));   // lundi 7 décembre 2026
```

**Mini-projet 0**

```java
public static LocalDate ajouterJoursOuvres(LocalDate debut, int n, Set<LocalDate> feries) {
    LocalDate d = debut;
    int restants = n;
    while (restants > 0) {
        d = d.plusDays(1);
        if (d.getDayOfWeek() != DayOfWeek.SUNDAY && !feries.contains(d)) {
            restants--;                       // un jour d'ouverture de consommé
        }
    }
    return d;
}

@Test void sauteLeDimanche() {
    assertEquals(LocalDate.of(2026, 12, 7), ajouterJoursOuvres(LocalDate.of(2026, 12, 5), 1, Set.of()));
}
@Test void sauteLesFeries() {
    assertEquals(LocalDate.of(2026, 12, 26),
            ajouterJoursOuvres(LocalDate.of(2026, 12, 24), 1, Set.of(LocalDate.of(2026, 12, 25))));
}
@Test void zeroJour() {
    assertEquals(LocalDate.of(2026, 12, 24), ajouterJoursOuvres(LocalDate.of(2026, 12, 24), 0, Set.of()));
}
```

## Chapitre 1 — Interfaces

**Exercice 1**

```java
default String etat() { return estDisponible() ? "disponible" : "emprunté"; }
```

**Exercice 2**

```java
public class Livre implements Empruntable, Comparable<Livre> {
    // ...
    @Override public int compareTo(Livre autre) { return titre.compareTo(autre.titre); }
}
Livre[] t = { new Livre("Zadig"), new Livre("Candide") };
Arrays.sort(t);   // Candide, Zadig
```

**Exercice 3**

```java
interface Notifiable { default String info() { return "Notifiable"; } }
interface Archivable { default String info() { return "Archivable"; } }

class Avis implements Notifiable, Archivable {
    @Override public String info() {          // obligatoire : conflit
        return Notifiable.super.info() + " + " + Archivable.super.info();
    }
}
```

**Mini-projet 1**

```java
public interface PolitiqueRetard {
    double penalite(int joursDeRetard);
    default boolean estEnRetard(int jours) { return jours > 0; }
}
public class PolitiqueStandard implements PolitiqueRetard {
    public double penalite(int j) { return estEnRetard(j) ? j * 0.50 : 0; }
}
public class PolitiqueEtudiant implements PolitiqueRetard {
    public double penalite(int j) { return estEnRetard(j) ? Math.min(j * 0.20, 5.0) : 0; }
}
public class Main {
    public static void main(String[] args) {
        PolitiqueRetard[] politiques = { new PolitiqueStandard(), new PolitiqueEtudiant() };
        for (int jours : new int[] {3, 10, 40})
            for (PolitiqueRetard p : politiques)
                System.out.printf("%-18s %2d j : %.2f €%n", p.getClass().getSimpleName(), jours, p.penalite(jours));
    }
}
```

## Chapitre 2 — Génériques et collections

**Exercice 1**

```java
public class Paire<A, B> {
    private final A premier; private final B second;
    public Paire(A premier, B second) { this.premier = premier; this.second = second; }
    public A premier() { return premier; }
    public B second() { return second; }
}
Paire<String, Integer> p = new Paire<>("Germinal", 1885);
```

**Exercice 2**

```java
static <T extends Comparable<T>> T max(List<T> liste) {
    if (liste.isEmpty()) throw new IllegalArgumentException("liste vide");
    T max = liste.get(0);
    for (T e : liste) if (e.compareTo(max) > 0) max = e;
    return max;
}
```

**Exercice 3**

```java
Map<String, Integer> compte = new TreeMap<>();
for (String mot : "le chat et le chien et le lapin".split(" ")) {
    compte.merge(mot, 1, Integer::sum);   // 1 si absent, sinon ancienne valeur + 1
}
// {chat=1, chien=1, et=2, lapin=1, le=3}
```

**Mini-projet 2**

```java
public interface Identifiable<ID> { ID getId(); }

public class Depot<T extends Identifiable<ID>, ID> {
    private final Map<ID, T> donnees = new LinkedHashMap<>();

    public T sauver(T objet) { donnees.put(objet.getId(), objet); return objet; }
    public Optional<T> trouver(ID id) { return Optional.ofNullable(donnees.get(id)); }
    public List<T> tous() { return new ArrayList<>(donnees.values()); }
    public boolean supprimer(ID id) { return donnees.remove(id) != null; }
    public long compter() { return donnees.size(); }
}

// Livre implements Identifiable<String> { public String getId() { return isbn; } ... }
// Membre implements Identifiable<Long>  { public Long getId() { return id; } ... }
Depot<Livre, String> livres = new Depot<>();
Depot<Membre, Long> membres = new Depot<>();
```

## Chapitre 3 — Exceptions

**Exercice 1**

```java
static int versEntier(String s, int parDefaut) {
    try { return Integer.parseInt(s.trim()); }
    catch (NumberFormatException | NullPointerException e) { return parDefaut; }
}
```

**Exercice 2** — Les ressources se ferment dans l'**ordre inverse** de leur ouverture : B, puis A.

```java
class Ressource implements AutoCloseable {
    private final String nom;
    Ressource(String nom) { this.nom = nom; System.out.println("ouvre " + nom); }
    @Override public void close() { System.out.println("ferme " + nom); }
}
try (Ressource a = new Ressource("A"); Ressource b = new Ressource("B")) {
    System.out.println("travail");
}
// ouvre A, ouvre B, travail, ferme B, ferme A
```

**Exercice 3** — La méthode affiche `finally`, puis renvoie `1`. La valeur de retour est calculée, ensuite le bloc `finally` s'exécute, puis la méthode se termine. (Un `return` placé *dans* le `finally` remplacerait la valeur : à ne jamais faire.)

**Mini-projet 3**

```java
public class LigneInvalideException extends Exception {
    public LigneInvalideException(int numero, String raison) { super("ligne " + numero + " : " + raison); }
}

public class ImportCsv {
    record Livre(String isbn, String titre, String auteur, int annee) { }

    static Livre lire(String ligne, int numero) throws LigneInvalideException {
        String[] c = ligne.split(";");
        if (c.length != 4) throw new LigneInvalideException(numero, "4 colonnes attendues, " + c.length + " trouvées");
        try {
            return new Livre(c[0].trim(), c[1].trim(), c[2].trim(), Integer.parseInt(c[3].trim()));
        } catch (NumberFormatException e) {
            throw new LigneInvalideException(numero, "année invalide « " + c[3] + " »");
        }
    }

    public static void main(String[] args) {
        List<Livre> livres = new ArrayList<>();
        List<String> erreurs = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(Path.of("catalogue.csv"))) {
            String ligne; int numero = 0;
            while ((ligne = r.readLine()) != null) {
                numero++;
                if (ligne.isBlank()) continue;
                try { livres.add(lire(ligne, numero)); }
                catch (LigneInvalideException e) { erreurs.add(e.getMessage()); }
            }
        } catch (IOException e) {
            System.err.println("Impossible de lire le fichier : " + e.getMessage());
            return;
        }
        System.out.println(livres.size() + " livres importés");
        erreurs.forEach(System.out::println);
    }
}
```

## Chapitre 4 — Lambdas, Streams et Optional

**Exercice 1**

```java
List<String> titres(List<Livre> livres, String genre) {
    return livres.stream().filter(l -> l.getGenre().equals(genre))
                 .map(l -> l.getTitre().toUpperCase()).sorted().toList();
}
```

**Exercice 2**

```java
Map<Integer, Long> parDecennie = livres.stream().collect(
        Collectors.groupingBy(l -> l.getAnnee() / 10 * 10, TreeMap::new, Collectors.counting()));
```

**Exercice 3**

```java
String emailDe(Map<Long, Membre> membres, long id) {
    return Optional.ofNullable(membres.get(id))
                   .map(Membre::getEmail)          // map renvoie un Optional vide si email est null
                   .orElse("inconnu");
}
```

**Mini-projet 4**

```java
record Emprunt(String isbn, long idMembre, LocalDate debut, LocalDate retour) { }

long enCours = emprunts.stream().filter(e -> e.retour() == null).count();

List<String> top3 = emprunts.stream()
        .collect(Collectors.groupingBy(Emprunt::isbn, Collectors.counting()))
        .entrySet().stream()
        .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
        .limit(3).map(Map.Entry::getKey).toList();

Optional<Long> plusActif = emprunts.stream()
        .collect(Collectors.groupingBy(Emprunt::idMembre, Collectors.counting()))
        .entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey);

double dureeMoyenne = emprunts.stream().filter(e -> e.retour() != null)
        .mapToLong(e -> ChronoUnit.DAYS.between(e.debut(), e.retour()))
        .average().orElse(0);

System.out.println("En cours : " + enCours);
System.out.println("Top 3 : " + top3);
System.out.println("Membre le plus actif : " + plusActif.map(String::valueOf).orElse("aucun"));
System.out.printf("Durée moyenne : %.1f jours%n", dureeMoyenne);
```

## Chapitre 5 — Annotations et réflexion

**Exercice 1**

```java
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
public @interface Min { int valeur(); }

// dans la boucle du validateur :
Min min = champ.getAnnotation(Min.class);
if (min != null && valeur instanceof Integer i && i < min.valeur()) {
    erreurs.add(champ.getName() + " doit être ≥ " + min.valeur());
}
```

**Exercice 2**

```java
static void decrire(Class<?> c) {
    System.out.println("Classe " + c.getSimpleName());
    for (Field f : c.getDeclaredFields())
        System.out.println("  champ   " + f.getType().getSimpleName() + " " + f.getName());
    for (Method m : c.getDeclaredMethods())
        System.out.println("  méthode " + m.getName() + "(" + m.getParameterCount() + " param.)");
}
```

**Exercice 3**

```java
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
public @interface Commande { String nom(); }

class Console {
    @Commande(nom = "aide")    public void aide()    { System.out.println("commandes : aide, liste, quitter"); }
    @Commande(nom = "liste")   public void liste()   { System.out.println("3 livres"); }
    @Commande(nom = "quitter") public void quitter() { System.out.println("au revoir"); }
}

static void executer(Object cible, String nom) throws Exception {
    for (Method m : cible.getClass().getDeclaredMethods()) {
        Commande c = m.getAnnotation(Commande.class);
        if (c != null && c.nom().equals(nom)) { m.invoke(cible); return; }
    }
    System.out.println("commande inconnue : " + nom);
}
```

**Mini-projet 5**

```java
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
public @interface Injecter { }

public class Conteneur {
    private final Map<Class<?>, Object> instances = new HashMap<>();

    public <T> T obtenir(Class<T> type) {
        Object existante = instances.get(type);
        if (existante != null) return type.cast(existante);
        try {
            T objet = type.getDeclaredConstructor().newInstance();
            instances.put(type, objet);                      // avant l'injection : évite les boucles
            for (Field champ : type.getDeclaredFields()) {
                if (champ.isAnnotationPresent(Injecter.class)) {
                    champ.setAccessible(true);
                    champ.set(objet, obtenir(champ.getType()));
                }
            }
            return objet;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Impossible de créer " + type.getName(), e);
        }
    }
}

class DepotLivres { List<String> titres() { return List.of("Germinal", "Candide"); } }
class ServiceEmprunt {
    @Injecter DepotLivres depot;
    void afficher() { System.out.println(depot.titres()); }
}
// new Conteneur().obtenir(ServiceEmprunt.class).afficher();  ->  [Germinal, Candide]
```

## Chapitre 6 — Records

**Exercice 1**

```java
public record Point(double x, double y) {
    public static final Point ORIGINE = new Point(0, 0);
    public double distance(Point autre) { return Math.hypot(x - autre.x, y - autre.y); }
}
```

**Exercice 2**

```java
public record Isbn(String valeur) {
    public Isbn {
        Objects.requireNonNull(valeur);
        valeur = valeur.replaceAll("[\\s-]", "");          // on peut réaffecter le paramètre
        if (!valeur.matches("\\d{13}")) throw new IllegalArgumentException("ISBN invalide : " + valeur);
    }
}
new Isbn("978-2-07-036002-4").valeur();   // "9782070360024"
```

**Exercice 3**

```java
public LivreDto avecTitre(String nouveau) { return new LivreDto(isbn, nouveau, auteur, annee); }
```

**Mini-projet 6**

```java
public record Membre(long id, String nom) { }

public record Releve(Membre membre, List<Emprunt> enCours, double penalites) {
    public Releve {
        enCours = List.copyOf(enCours);
        if (penalites < 0) throw new IllegalArgumentException("pénalités négatives");
    }
}

static Releve releve(Membre m, List<Emprunt> tous, LocalDate aujourdhui) {
    List<Emprunt> siens = tous.stream().filter(e -> e.idMembre() == m.id()).toList();
    double penalites = siens.stream()
            .filter(e -> e.estEnRetard(aujourdhui))
            .mapToLong(e -> ChronoUnit.DAYS.between(e.finPrevue(), aujourdhui))
            .sum() * 0.50;
    return new Releve(m, siens, penalites);
}
```

## Chapitre 7 — Classes scellées et pattern matching

**Exercice 1**

```java
if (o instanceof String s && s.length() > 3) { /* ... */ }
```

**Exercice 2**

```java
sealed interface Forme permits Cercle, Rectangle, Triangle {
    double aire();
}
record Cercle(double rayon) implements Forme {
    public double aire() { return Math.PI * rayon * rayon; }
}
record Rectangle(double largeur, double hauteur) implements Forme {
    public double aire() { return largeur * hauteur; }
}
record Triangle(double base, double hauteur) implements Forme {
    public double aire() { return base * hauteur / 2; }
}
```

**Exercice 3**

```java
sealed interface Resultat<T> permits Succes, Echec { }
record Succes<T>(T valeur) implements Resultat<T> { }
record Echec<T>(String raison) implements Resultat<T> { }

static <T> void afficher(Resultat<T> r) {
    if (r instanceof Succes<T> s) {
        System.out.println("OK : " + s.valeur());
    } else if (r instanceof Echec<T> e) {
        System.out.println("Erreur : " + e.raison());
    }
}
// afficher(new Succes<>(42));             ->  OK : 42
// afficher(new Echec<>("ISBN inconnu"));  ->  Erreur : ISBN inconnu
```

**TP 7, questions 3 et 4**

```java
record BandeDessinee(String titre, int planches) implements Document {
    public double tarifJournalier() { return 0.15; }
}
// dans decrire(), avant le throw :
if (doc instanceof BandeDessinee b) return "BD de " + b.planches() + " planches";
```

La façon B (méthode abstraite) a signalé l'oubli dès la compilation ; la façon A ne l'a révélé qu'à l'exécution.

**Mini-projet 7**

```java
sealed interface Evenement permits Emprunte, Rendu, RetardConstate {
    String isbn();
    String ligne();
}
record Emprunte(String isbn, long idMembre, LocalDate date) implements Evenement {
    public String ligne() { return date + " : membre " + idMembre + " emprunte " + isbn; }
}
record Rendu(String isbn, long idMembre, LocalDate date) implements Evenement {
    public String ligne() { return date + " : membre " + idMembre + " rend " + isbn; }
}
record RetardConstate(String isbn, long idMembre, LocalDate date, int jours) implements Evenement {
    public String ligne() { return date + " : RETARD de " + jours + " j sur " + isbn; }
}

static void traiter(List<Evenement> evenements) {
    evenements.stream().map(Evenement::ligne).forEach(System.out::println);

    double penalites = evenements.stream()
            .mapToDouble(e -> e instanceof RetardConstate r ? r.jours() * 0.50 : 0)
            .sum();

    Set<String> empruntes = new LinkedHashSet<>();
    for (Evenement e : evenements) {               // l'ordre chronologique compte
        if (e instanceof Emprunte) empruntes.add(e.isbn());
        else if (e instanceof Rendu) empruntes.remove(e.isbn());
    }
    System.out.printf("Pénalités : %.2f € — encore empruntés : %s%n", penalites, empruntes);
}
```

## Chapitre 8 — Concurrence

**Exercice 1**

```java
Thread t = new Thread(() -> System.out.println("Je suis " + Thread.currentThread().getName()), "bonjour");
t.start();
t.join();
```

**Exercice 2** — Avec un simple `int`, des incréments se perdent (`compteur[0]++` n'est pas atomique) : on obtient moins de 400 000. Avec `AtomicInteger`, on obtient exactement 400 000.

```java
AtomicInteger compteur = new AtomicInteger();
List<Thread> threads = new ArrayList<>();
for (int i = 0; i < 4; i++) {
    Thread t = new Thread(() -> { for (int j = 0; j < 100_000; j++) compteur.incrementAndGet(); });
    threads.add(t);
    t.start();
}
for (Thread t : threads) t.join();
System.out.println(compteur.get());   // 400000
```

**Exercice 3**

```java
ExecutorService pool = Executors.newFixedThreadPool(8);
try {
    List<Future<Integer>> futurs = new ArrayList<>();
    for (int i = 1; i <= 1000; i++) {
        int n = i;
        futurs.add(pool.submit(() -> n));
    }
    long somme = 0;
    for (Future<Integer> f : futurs) somme += f.get();   // get() attend chaque résultat
    System.out.println(somme);   // 500500
} finally {
    pool.shutdown();
}
```

**TP 8, question 3** — Avec un calcul pur, passer de 4 à 50 threads n'apporte **rien** (parfois même un peu de lenteur) : la limite est le nombre de cœurs du processeur.

**Mini-projet 8** — Il faut 100 requêtes (20 ISBN × 5 bibliothèques) d'au plus 800 ms chacune : avec 100 threads, elles s'exécutent toutes en même temps.

```java
public class Partenaires {
    record Reponse(String bibliotheque, String isbn, boolean present) { }

    static Reponse interroger(String biblio, String isbn) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(100, 801));
        if (biblio.equals("Nord") && ThreadLocalRandom.current().nextInt(5) == 0) {
            throw new IllegalStateException("Nord ne répond pas");
        }
        return new Reponse(biblio, isbn, ThreadLocalRandom.current().nextBoolean());
    }

    public static void main(String[] args) throws InterruptedException {
        List<String> biblios = List.of("Centre", "Nord", "Sud", "Est", "Ouest");
        List<String> isbns = IntStream.rangeClosed(1, 20).mapToObj(i -> "ISBN-" + i).toList();
        Map<String, List<String>> disponibilites = new ConcurrentHashMap<>();
        AtomicInteger echecs = new AtomicInteger();

        long debut = System.nanoTime();
        ExecutorService pool = Executors.newFixedThreadPool(isbns.size() * biblios.size());
        try {
            for (String isbn : isbns) {
                for (String b : biblios) {
                    pool.submit(() -> {
                        try {
                            Reponse r = interroger(b, isbn);
                            if (r.present()) {
                                disponibilites.computeIfAbsent(isbn, k -> new CopyOnWriteArrayList<>()).add(b);
                            }
                        } catch (Exception e) {
                            echecs.incrementAndGet();
                        }
                    });
                }
            }
        } finally {
            pool.shutdown();
        }
        pool.awaitTermination(10, TimeUnit.SECONDS);
        long ms = (System.nanoTime() - debut) / 1_000_000;
        new TreeMap<>(disponibilites).forEach((isbn, l) -> System.out.println(isbn + " -> " + l));
        System.out.println(echecs.get() + " échecs, durée totale " + ms + " ms");
    }
}
```

*Bonus Java 21 :* remplacez le pool fixe par `Executors.newVirtualThreadPerTaskExecutor()` ; le nombre de threads n'a plus besoin d'être calculé.

## Chapitre 9 — Défis de la synthèse

**Défi 1**

```java
public List<Emprunt> enRetard(LocalDate aujourdhui) {
    return emprunts.filtrer(e -> e.enCours() && e.joursDeRetard(aujourdhui) > 0).stream()
            .sorted(Comparator.comparingLong((Emprunt e) -> e.joursDeRetard(aujourdhui)).reversed())
            .toList();
}
```

**Défi 2**

```java
public Emprunt prolonger(long idEmprunt, LocalDate aujourdhui) throws EmpruntImpossibleException {
    Emprunt e = emprunts.trouver(idEmprunt)
            .orElseThrow(() -> new IllegalArgumentException("emprunt inconnu : " + idEmprunt));
    if (!e.enCours()) {
        throw new EmpruntImpossibleException("emprunt déjà rendu");
    }
    if (e.joursDeRetard(aujourdhui) > 0) {
        throw new EmpruntImpossibleException("impossible de prolonger un emprunt en retard");
    }
    if (e.finPrevue().isAfter(Calendrier.dateRetour(e.debut(), DUREE_JOURS))) {
        throw new EmpruntImpossibleException("emprunt déjà prolongé une fois");
    }
    Emprunt prolonge = new Emprunt(e.id(), e.isbn(), e.idMembre(), e.debut(),
            Calendrier.dateRetour(e.finPrevue(), 7), null);
    return emprunts.sauver(prolonge);
}
```

**Défi 3**

```java
public String rapport(LocalDate aujourdhui) {
    return """
            === Rapport du %s ===
            Livres au catalogue : %d
            Emprunts en cours   : %d
            Emprunts en retard  : %d
            Top 3               : %s
            """.formatted(aujourdhui, livres.compter(),
                    emprunts.filtrer(Emprunt::enCours).size(),
                    enRetard(aujourdhui).size(),
                    String.join(", ", plusEmpruntes(3)));
}
```

# De Core Java à Java EE et Quarkus {.annexe .b}

Ce tableau résume où chaque notion du livre réapparaît dans un projet Java EE (voir *Java EE, une introduction complète*) ou Quarkus (voir *Apprendre Quarkus*).

| Notion | Dans Java EE | Dans Quarkus |
|---|---|---|
| Projet Maven | Packaging `war`, déployé dans le serveur | Projet généré par code.quarkus.io, `quarkus-maven-plugin` |
| Tests JUnit 5 | Tests unitaires classiques | `@QuarkusTest`, tests de l'API REST |
| `java.time` | Colonnes de date des entités JPA | Idem |
| Interfaces | Les API (`javax.*`) ne sont que des interfaces ; le serveur les implémente | `PanacheRepository<T>`, `ExceptionMapper<E>` |
| Méthodes par défaut | — | Les méthodes de `PanacheRepository` sont des méthodes par défaut : on hérite de `findAll`, `persist`… |
| Génériques | `TypedQuery<T>`, `List<T>` dans les ressources REST | `PanacheRepository<Livre>`, `PanacheEntityBase` |
| Collections | Les réponses JSON de listes | Idem, plus `Map` pour les paramètres et la configuration |
| Exceptions | Une `RuntimeException` annule la transaction | `ExceptionMapper`, `WebApplicationException`, `NotFoundException` |
| Lambdas, Streams | — | `Livre.streamAll()`, conversion entité → DTO |
| Optional | — | `findByIdOptional(id).orElseThrow(NotFoundException::new)` |
| Annotations | `@Path`, `@Inject`, `@Entity`, `@Transactional`… lues **au démarrage** | Les mêmes, lues **à la compilation** (build) |
| Réflexion | Le cœur du fonctionnement des serveurs | Évitée autant que possible (démarrage rapide, compilation native) |
| Records | — (Java EE 8 est antérieur aux records) | DTO REST (sérialisés en JSON par Jackson) |
| Classes scellées | — | Modéliser les résultats métier, puis traduction en code HTTP |
| Concurrence | Pools de threads gérés par le serveur | Pools « worker » gérés par Quarkus ; avec Java 21, `@RunOnVirtualThread` |
| Projet de synthèse | — | Point de départ du livre *Apprendre Quarkus* |

<div class="box resume" markdown="1">
Pour la suite

Vous avez maintenant tout le bagage Java nécessaire. Le livre *Apprendre Quarkus* reprend la bibliothèque fil rouge et la transforme en véritable API REST, avec une base PostgreSQL démarrée automatiquement (Dev Services), Hibernate ORM avec Panache et l'injection CDI.
</div>
