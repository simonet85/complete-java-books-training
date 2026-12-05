% JPA approfondi
<style>
/* propre au tome JPA : étiquette du SQL réel envoyé par Hibernate */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.6pt; line-height: 1.25; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">JPA approfondi<br>des objets Java sur Oracle</div>
  <div class="s">Entités, EntityManager et cycle de vie, relations, chargement,<br>JPQL et Criteria, verrouillage, vues, procédures et triggers</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Jakarta Persistence 3.2 · Hibernate ORM 7.1 · Oracle Database 21c XE<br>Projet fil rouge : la bibliothèque, suite des livres <em>Core Java</em>, <em>Apprendre Quarkus</em>, <em>UML et modélisation</em> et <em>SQL et Oracle</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le cinquième de la série. Le tome *SQL et Oracle* a créé les tables de la bibliothèque et appris à les interroger en SQL. Ici, on revient du côté Java : on manipule ces mêmes tables **comme des objets**, avec **JPA** (*Jakarta Persistence*), la norme Java de la persistance, et **Hibernate**, son implémentation la plus répandue, celle que Quarkus utilise. *Apprendre Quarkus* s'en servait déjà sans regarder sous le capot ; ce livre ouvre le capot.

Chaque chapitre suit le même plan que les livres précédents : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Tout le code de ce livre vient du projet `code/bibliotheque-jpa` et a été exécuté par des tests JUnit sur Oracle Database 21c XE. Chaque résultat cité dans le texte est vérifié par une assertion. Les blocs marqués **SQL envoyé par Hibernate** sont les requêtes réellement envoyées à Oracle, notées par programme pendant les tests ; seuls des retours à la ligne ont été ajoutés. Chaque test repart du schéma et des données du tome SQL.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Pour démarrer</p>
<p><span class="n">0</span>L'atelier : Hibernate sur la base du tome SQL</p>
<p><span class="n">1</span>Entités et attributs</p>
<p><span class="n">2</span>L'EntityManager et le cycle de vie</p>
<p class="tp-part">Relier et charger</p>
<p><span class="n">3</span>Les relations</p>
<p><span class="n">4</span>Le chargement : LAZY, N+1 et JOIN FETCH</p>
<p><span class="n">5</span>Interroger : JPQL, Criteria et SQL natif</p>
<p class="tp-part">Aller plus loin</p>
<p><span class="n">6</span>La concurrence : verrous optimiste et pessimiste</p>
<p><span class="n">7</span>Réutiliser la base : vue, procédure, fonction et trigger</p>
<p><span class="n">8</span>Projet de synthèse : les services de la bibliothèque</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : annotations, EntityManager et JPQL</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le tome SQL a laissé une base complète : douze livres, seize exemplaires, huit personnes, quinze emprunts, cinq réservations, une vue, une procédure, une fonction et un trigger. On ne recrée rien : les entités Java sont **posées sur ces tables existantes** (chapitres 0 et 1). On apprend ensuite comment Hibernate suit les objets (chapitre 2), relie les tables (chapitre 3), les charge sans gaspiller de requêtes (chapitre 4) et les interroge (chapitre 5). On règle le piège des « deux guichets » laissé ouvert par le tome SQL (chapitre 6), on réutilise le PL/SQL existant (chapitre 7), et l'on termine avec les services d'emprunt et de réservation (chapitre 8).

</section>

# L'atelier : Hibernate sur la base du tome SQL {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre le problème que JPA résout : le décalage entre objets et tables ;
- lire le projet `bibliotheque-jpa` : `pom.xml`, `persistence.xml`, tests ;
- charger un premier livre avec `find` et voir le SQL qu'Hibernate envoie.
</div>

<div class="box clair" markdown="1">
En clair

Java pense en **objets** reliés par des références ; Oracle pense en **lignes** reliées par des clés. Sans aide, chaque programme écrit à la main le SQL qui passe de l'un à l'autre. **JPA** est la norme qui décrit cette correspondance avec des annotations ; **Hibernate** lit ces annotations et écrit le SQL à notre place. On l'appelle un **ORM** (*Object-Relational Mapping*).
</div>

## Le décalage objet-relationnel

| En Java | Dans Oracle | Ce que JPA fait |
|---|---|---|
| un objet `Livre` | une ligne de la table `livre` | une **entité** : la classe annotée `@Entity` |
| l'identité de l'objet (`==`) | la clé primaire `id` | `@Id` ; un seul objet par ligne dans un même contexte (chapitre 2) |
| une référence `exemplaire.livre` | une clé étrangère `livre_id` | `@ManyToOne` (chapitre 3) |
| une liste `livre.exemplaires` | aucune colonne : une requête sur `exemplaire` | `@OneToMany(mappedBy = …)` (chapitre 3) |
| un `Isbn`, un `LocalDate`, un `enum` | `VARCHAR2`, `DATE` | convertisseurs, `@Enumerated` (chapitre 1) |
| on suit des références | on écrit des jointures | chargement paresseux ou `JOIN FETCH` (chapitre 4) |

La dernière ligne est la plus sournoise : suivre des références « gratuitement » en Java peut coûter une requête par objet. Le chapitre 4 la mesure.

## JPA, Jakarta Persistence et Hibernate

JPA s'appelait *Java Persistence API* ; depuis son passage à la fondation Eclipse, c'est **Jakarta Persistence**, et ses classes sont dans le paquetage `jakarta.persistence` (au lieu de `javax.persistence` dans les projets anciens). Ce livre utilise **Jakarta Persistence 3.2** et **Hibernate ORM 7.1**, la version qu'embarque Quarkus 3.27, le Quarkus du tome 2. Tout ce qui s'écrit avec `jakarta.persistence` fonctionne avec n'importe quelle implémentation ; quand le livre utilise une particularité d'Hibernate (`org.hibernate…`), il le signale.

## Le projet `bibliotheque-jpa`

| Fichier | Contenu |
|---|---|
| `pom.xml` | Java 17, `hibernate-core` 7.1, le pilote JDBC `ojdbc11`, JUnit 5 |
| `src/main/resources/META-INF/persistence.xml` | l'**unité de persistance** : les entités et la connexion à Oracle |
| `src/main/java/…/catalogue`, `membres`, `emprunts`, `reservations` | les entités et les services, rangés comme dans le tome UML |
| `ajouts-jpa.sql` | ce que ce livre ajoute au schéma du tome SQL : une colonne `version` et la vue `emprunt_etat` |
| `plsql-tome-sql.sql` | la procédure, la fonction et le trigger du tome SQL, utilisés au chapitre 7 |
| `src/test/java/…` | un test par chapitre ; `BaseDeTest` remet la base à zéro avant chaque test |
| `sorties/` | le SQL noté pendant les tests, recopié dans ce livre |

Le projet n'a pas de schéma à lui : `pom.xml` va chercher `schema.sql` et `donnees.sql` directement dans le dossier `bibliotheque-sql` du tome précédent.

## L'unité de persistance

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_2.xsd"
             version="3.2">

    <persistence-unit name="bibliotheque">
        <class>fr.exemple.bibliotheque.catalogue.Livre</class>
        <class>fr.exemple.bibliotheque.catalogue.Exemplaire</class>
        <class>fr.exemple.bibliotheque.membres.Personne</class>
        <class>fr.exemple.bibliotheque.membres.Membre</class>
        <class>fr.exemple.bibliotheque.membres.Bibliothecaire</class>
        <class>fr.exemple.bibliotheque.emprunts.Emprunt</class>
        <class>fr.exemple.bibliotheque.reservations.Reservation</class>
        <class>fr.exemple.bibliotheque.emprunts.EmpruntEtat</class>
        <class>fr.exemple.bibliotheque.catalogue.IsbnConverter</class>

        <properties>
            <property name="jakarta.persistence.jdbc.driver" value="oracle.jdbc.OracleDriver"/>
            <property name="jakarta.persistence.jdbc.url" value="jdbc:oracle:thin:@//localhost:1522/XEPDB1"/>
            <property name="jakarta.persistence.jdbc.user" value="biblio"/>
            <property name="jakarta.persistence.jdbc.password" value="biblio"/>
            <!-- Les tables existent déjà (tome SQL) : Hibernate vérifie seulement qu'elles correspondent -->
            <property name="hibernate.hbm2ddl.auto" value="validate"/>
        </properties>
    </persistence-unit>
</persistence>
```

L'unité s'appelle `bibliotheque` ; elle liste les entités, puis la connexion JDBC : la base `XEPDB1` du conteneur `biblio-oracle`, sur le port 1522, avec l'utilisateur `biblio`. La propriété la plus importante est la dernière : **`hibernate.hbm2ddl.auto = validate`**. Hibernate pourrait créer les tables lui-même à partir des entités (`create`) ; ici, elles existent déjà et appartiennent au tome SQL. En mode `validate`, Hibernate se contente de **vérifier au démarrage** que chaque entité correspond à une table et chaque attribut à une colonne du bon type, et refuse de démarrer sinon.

<div class="box clair" markdown="1">
Et dans Quarkus ?

Quarkus n'a pas de `persistence.xml` : la même configuration s'écrit dans `application.properties` (`quarkus.datasource.jdbc.url`, `quarkus.hibernate-orm.schema-management.strategy=validate`…), et Quarkus trouve les entités tout seul. Les annotations et l'`EntityManager` de ce livre, eux, sont identiques.
</div>

## Une base neuve pour chaque test

```java
@BeforeEach
void remettreLaBaseAZero() throws SQLException {
    try (Connection c = DriverManager.getConnection(URL, "biblio", "biblio");
         Statement s = c.createStatement()) {
        s.execute("""
                BEGIN
                  FOR o IN (SELECT object_name, object_type FROM user_objects
                            WHERE object_type IN ('VIEW', 'PROCEDURE', 'FUNCTION', 'SEQUENCE')
                              AND object_name NOT LIKE 'ISEQ$$%') LOOP
                    EXECUTE IMMEDIATE 'DROP ' || o.object_type || ' ' || o.object_name;
                  END LOOP;
                  FOR t IN (SELECT table_name FROM user_tables) LOOP
                    EXECUTE IMMEDIATE 'DROP TABLE ' || t.table_name || ' CASCADE CONSTRAINTS PURGE';
                  END LOOP;
                END;""");
        for (String instruction : instructions("schema.sql")) {
            s.execute(instruction);
        }
        for (String instruction : instructions("donnees.sql")) {
            s.execute(instruction);
        }
        for (String instruction : instructions("ajouts-jpa.sql")) {
            s.execute(instruction);
        }
        for (String bloc : blocsSupplementaires()) {
            s.execute(bloc);
        }
    }
    JournalSql.vider();
}
```

Avant chaque test, `remettreLaBaseAZero` supprime tous les objets de l'utilisateur `biblio`, puis rejoue `schema.sql`, `donnees.sql` et `ajouts-jpa.sql`. Chaque test part donc des données du tome SQL, quoi que le précédent ait modifié ; et, comme dans ce tome, **aujourd'hui, c'est le 10 décembre 2026** (constante `AUJOURDHUI` et horloge `HORLOGE` de `BaseDeTest`).

Pour voir ce qu'Hibernate envoie, l'unité de persistance est créée avec un **inspecteur de requêtes** (`StatementInspector`, une interface d'Hibernate) : la classe de test `JournalSql` note chaque requête au passage, sans la modifier.

```java
public class JournalSql implements StatementInspector {

    private static final List<String> REQUETES = new ArrayList<>();

    @Override
    public String inspect(String sql) {
        synchronized (REQUETES) {
            REQUETES.add(sql);
        }
        return sql;
    }
```

## Premier contact : `find`

```java
package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.exemple.bibliotheque.catalogue.Livre;
import org.junit.jupiter.api.Test;

class AtelierTest extends BaseDeTest {

    @Test
    void trouverUnLivreParSaCle() {
        Livre livre = emf().callInTransaction(em -> em.find(Livre.class, 2L));

        assertEquals("Germinal", livre.titre());
        assertEquals("Émile Zola", livre.auteur());
        JournalSql.enregistrer("ch00-find");
    }
}
```

`emf()` rend l'`EntityManagerFactory`, la fabrique créée une seule fois à partir de l'unité `bibliotheque`. `callInTransaction` (nouveauté de Jakarta Persistence 3.2) ouvre un `EntityManager`, démarre une transaction, exécute la fonction, valide la transaction, ferme l'`EntityManager` et rend le résultat. `em.find(Livre.class, 2L)` demande « le livre de clé 2 ». Voici ce qui est parti vers Oracle :

<p class="res">SQL envoyé par Hibernate</p>

```sql
select l1_0.id,l1_0.annee,l1_0.auteur,l1_0.genre,l1_0.isbn,l1_0.titre,l1_0.version
  from livre l1_0
  where l1_0.id=?
```

Une seule requête, écrite par Hibernate à partir des annotations de `Livre` : toutes les colonnes de la table, une condition sur la clé, et un `?` à la place de la valeur, transmise à part (une **requête paramétrée**, le chapitre 5 explique pourquoi). Les alias `l1_0` sont générés par Hibernate.

<div class="box tp" markdown="1">
TP guidé 0 — Lancer les tests

1. Démarrez Oracle : `docker start biblio-oracle` (ou la commande `docker run` du tome SQL, chapitre 0). L'utilisateur `biblio` doit exister : script `utilisateur.sql` du tome SQL, en `SYSTEM`.
2. Dans `code/bibliotheque-jpa`, lancez `mvn test -Dtest=AtelierTest`. Le premier lancement télécharge Hibernate et le pilote Oracle.
3. Ouvrez `sorties/ch00-find.txt` : vous y retrouvez la requête ci-dessus.
4. Lancez enfin `mvn test` : tous les tests du livre s'exécutent, chacun sur une base remise à zéro.
</div>

<div class="box piege" markdown="1">
Piège : Hibernate refuse de démarrer

Si un test échoue avant même de commencer avec une `SchemaManagementException`, c'est le mode `validate` qui a trouvé une différence entre une entité et une table : une colonne manquante ou d'un autre type. Lisez la fin du message, il nomme la table et la colonne. Si l'erreur est une `SQLRecoverableException` ou parle de connexion refusée, c'est le conteneur Oracle qui n'est pas démarré.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Citez deux différences entre la façon dont Java relie un livre à ses exemplaires et la façon dont Oracle le fait.
2. ★ On renomme l'attribut `titre` de `Livre` en `intitule`, sans autre changement. Que fait Hibernate au démarrage, et pourquoi ?
3. ★★ Que rend `em.find(Livre.class, 99L)` ? Écrivez le test qui le vérifie.
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Compter les livres

Écrivez un test qui compte les livres de la bibliothèque avec la requête JPQL `select count(l) from Livre l` (le chapitre 5 détaille JPQL ; `createQuery(…, Long.class).getSingleResult()` suffit ici).
</div>

<div class="box retenir" markdown="1">
À retenir

- JPA (Jakarta Persistence) décrit la correspondance objets-tables ; Hibernate l'applique et écrit le SQL.
- `persistence.xml` déclare l'unité de persistance ; `validate` vérifie le schéma existant sans le modifier.
- `EntityManagerFactory` : une par application ; `EntityManager` : un par unité de travail.
- `find(Classe, clé)` lit une ligne par sa clé primaire.
</div>

# Entités et attributs {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire une entité sur une table existante : `@Entity`, `@Table`, `@Id`, `@Column` ;
- laisser Oracle attribuer les clés avec `IDENTITY` ;
- mapper des dates (`LocalDate`), une énumération et un objet valeur (`Isbn`) ;
- savoir ce que les attributs de `@Column` protègent… et ce qu'ils ne protègent pas.
</div>

<div class="box clair" markdown="1">
En clair

Une **entité** est une classe Java dont chaque objet correspond à une ligne d'une table. Les annotations disent quelle table, quelle colonne pour chaque attribut, et quelle colonne sert de clé. Tout le reste est du Java ordinaire : constructeurs, méthodes métier, objets valeur.
</div>

## L'entité `Livre`

```java
@Entity
@Table(name = "livre")
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 13)
    private Isbn isbn; // converti par IsbnConverter

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(nullable = false, length = 100)
    private String auteur;

    @Column(length = 30)
    private String genre;

    private Integer annee;

    @Version // verrouillage optimiste (chapitre 6)
    private int version;
```

| Annotation | Rôle |
|---|---|
| `@Entity` | la classe est une entité ; son nom JPQL est `Livre` |
| `@Table(name = "livre")` | la table ; sans elle, Hibernate prendrait le nom de la classe |
| `@Id` | l'attribut qui correspond à la clé primaire |
| `@GeneratedValue(strategy = IDENTITY)` | la clé est fournie par la colonne `IDENTITY` d'Oracle |
| `@Column(...)` | la colonne : nom, longueur, obligatoire, unique ; facultative si le nom est le même |
| `@Version` | le compteur du verrouillage optimiste (chapitre 6) |

`annee`, sans annotation, est quand même persistant : **par défaut, tout attribut d'une entité est une colonne** du même nom. Pour exclure un attribut, on le marque `@Transient`.

Deux détails de conception viennent des tomes précédents. Le constructeur sans argument est `protected` : JPA l'exige pour recréer les objets lus en base, mais le reste du programme doit passer par le constructeur complet. Et il n'y a **pas de setters** : on change un titre par une méthode métier, `changerTitre`. Hibernate lit et écrit les attributs directement (c'est l'**accès par champ**, choisi parce que `@Id` est posé sur un champ), il n'a pas besoin de getters ni de setters.

## La clé fournie par Oracle

Dans le schéma du tome SQL, `id` est une colonne `GENERATED BY DEFAULT AS IDENTITY (START WITH 100)`. `GenerationType.IDENTITY` dit à Hibernate : ne fournis pas la clé, laisse Oracle la choisir, et relis-la.

```java
@Test
void persisterUnLivre() {
    Livre lion = new Livre(new Isbn("9782070612758"), "Le Lion", "Joseph Kessel", "roman", 1958);

    emf().runInTransaction(em -> {
        em.persist(lion);
        // IDENTITY : la base attribue la clé, Hibernate fait l'INSERT tout de suite pour la connaître
        assertNotNull(lion.id());
    });

    assertEquals(100L, lion.id()); // START WITH 100 dans schema.sql
    JournalSql.enregistrer("ch01-persist");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
insert into livre (annee,auteur,genre,isbn,titre,version,id)
  values (?,?,?,?,?,?,default)
```

`default` à la place de l'`id` : Oracle prend le prochain numéro de la colonne, 100. Hibernate récupère ce numéro par JDBC et le range dans l'objet. Conséquence importante : avec `IDENTITY`, **l'`INSERT` part dès l'appel à `persist`**, et non à la fin de la transaction, puisque c'est le seul moyen de connaître la clé. L'assertion `assertNotNull(lion.id())`, placée **avant** la fin de la transaction, le vérifie.

<div class="box clair" markdown="1">
Et les séquences ?

`GenerationType.SEQUENCE` lit la clé dans une **séquence** Oracle avant l'`INSERT`, ce qui permet de regrouper les insertions. C'est souvent plus rapide pour de gros volumes, mais il faut créer la séquence ; ce livre garde les colonnes `IDENTITY` du tome SQL.
</div>

## Dates et énumérations

```java
@Column(nullable = false)
private LocalDate debut;

@Column(name = "fin_prevue", nullable = false)
private LocalDate finPrevue;

private LocalDate retour;
```

Une colonne Oracle `DATE` devient un `LocalDate` sans aucune annotation : Hibernate connaît la correspondance. (Une `DATE` Oracle contient aussi une heure ; pour la bibliothèque, seule la date compte.) Le test `lesDatesSontDesLocalDate` lit l'adhésion d'Awa Koné : `LocalDate.of(2025, 1, 15)`.

L'état d'une réservation est une énumération Java, rangée en toutes lettres dans la colonne `etat` :

```java
// L'état d'une réservation résulte de décisions : il est enregistré, en toutes lettres.
@Enumerated(EnumType.STRING)
@Column(nullable = false, length = 10)
private EtatReservation etat = EtatReservation.EN_ATTENTE;
```

`EnumType.STRING` écrit le **nom** de la constante (`'DISPONIBLE'`), exactement ce qu'attend la contrainte `reservation_etat_ck` du tome SQL. La réservation 5 se relit avec l'état `EtatReservation.DISPONIBLE`.

<div class="box piege" markdown="1">
Piège : `@Enumerated` sans `STRING`

Sans `EnumType.STRING`, JPA range le **rang** de la constante (`ORDINAL`) : 0, 1, 2… Le jour où quelqu'un ajoute une constante au milieu de l'énumération, toutes les lignes existantes changent de sens sans qu'aucune erreur ne soit signalée. Écrivez toujours `@Enumerated(EnumType.STRING)`.
</div>

## Un objet valeur : l'ISBN

Dans le tome UML, l'ISBN n'est pas une simple chaîne : c'est un **objet valeur**, toujours valide.

```java
package fr.exemple.bibliotheque.catalogue;

/** Un ISBN à 13 chiffres : un objet valeur, toujours valide. */
public record Isbn(String valeur) {

    public Isbn {
        if (valeur == null || !valeur.matches("\\d{13}")) {
            throw new IllegalArgumentException("ISBN invalide : " + valeur);
        }
    }

    @Override
    public String toString() {
        return valeur;
    }
}
```

Oracle ne connaît pas `Isbn` : il faut un **convertisseur**, qui traduit dans les deux sens.

```java
package fr.exemple.bibliotheque.catalogue;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Traduit un Isbn en VARCHAR2 et inversement ; autoApply : pour tous les attributs de type Isbn. */
@Converter(autoApply = true)
public class IsbnConverter implements AttributeConverter<Isbn, String> {

    @Override
    public String convertToDatabaseColumn(Isbn isbn) {
        return isbn == null ? null : isbn.valeur();
    }

    @Override
    public Isbn convertToEntityAttribute(String valeur) {
        return valeur == null ? null : new Isbn(valeur);
    }
}
```

`autoApply = true` applique le convertisseur à **tout** attribut de type `Isbn`, sans annotation supplémentaire. Le livre 1 se relit avec `new Isbn("9782070360024")` (les records comparent leurs composants avec `equals`) ; et un ISBN invalide n'arrive jamais jusqu'à la base, le constructeur refuse `new Isbn("978207")` avec le message `ISBN invalide : 978207`.

## Ce que `@Column` ne protège pas

`Livre` déclare `@Column(length = 30)` sur `genre` et `unique = true` sur `isbn`. On pourrait croire qu'Hibernate vérifie ces règles. Il n'en est rien :

```java
@Test
void lengthNeProtegeRien() {
    Livre livre = new Livre(new Isbn("9782070612758"), "Le Lion", "Joseph Kessel", "x".repeat(31), 1958);

    RuntimeException e = assertThrows(RuntimeException.class,
            () -> emf().runInTransaction(em -> em.persist(livre)));

    assertTrue(racine(e).getMessage().startsWith("ORA-12899"), racine(e).getMessage());
}
```

Hibernate envoie l'`INSERT` tel quel ; c'est **Oracle** qui refuse, avec `ORA-12899` : « valeur trop grande pour la colonne GENRE (réelle : 31, maximum : 30) ». De même, un second Germinal avec le même ISBN est refusé par Oracle (`ORA-00001`, contrainte `LIVRE_ISBN_UK`), pas par Hibernate (test `uniqueNeProtegeRien`). La méthode `racine` de `BaseDeTest` remonte la chaîne des causes jusqu'à l'erreur Oracle.

<div class="box piege" markdown="1">
Piège : `length`, `unique`, `nullable` servent à créer le schéma

Ces attributs de `@Column` servent quand Hibernate **crée** les tables (`hbm2ddl.auto = create`). En mode `validate`, sur une base existante, ils ne protègent rien : ce sont les contraintes de la base qui font le travail. Gardez-les quand même, ils documentent le schéma ; mais pour valider les données **avant** la base, il faut du code (le constructeur d'`Isbn`) ou Jakarta Validation (`@Size`, `@NotNull`), présenté dans *Apprendre Quarkus*.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Lire les entités

1. Lancez `mvn test -Dtest=EntitesTest`, puis ouvrez `sorties/ch01-persist.txt`.
2. Pour chaque attribut de `Membre`, `Exemplaire` et `Emprunt`, retrouvez la colonne de `schema.sql` (tome SQL) qui lui correspond.
3. Dans `Livre`, remplacez `length = 13` par `length = 12` sur `isbn` et relancez : le mode `validate` le remarque-t-il ? Remettez `13`, puis remplacez le type de `annee` par `String` et relancez. Comparez les deux résultats et expliquez-les. Remettez `Integer`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi `Livre` a-t-il un constructeur sans argument, et pourquoi est-il `protected` plutôt que `public` ?
2. ★★ Écrivez la requête qui retrouve le titre du livre d'ISBN `9782253004226`. Le paramètre est-il une `String` ou un `Isbn` ?
3. ★★ Que se passerait-il si l'on retirait `EnumType.STRING` de `Reservation`, sur la base existante ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Un nouveau membre

Paul N'Guessan (personne 8) n'a encore aucun rôle. Écrivez un test qui l'inscrit comme membre, carte `C-007`, avec la date d'aujourd'hui, et vérifiez la clé attribuée par Oracle.
</div>

<div class="box retenir" markdown="1">
À retenir

- `@Entity`, `@Table`, `@Id`, `@Column` ; tout attribut est persistant par défaut (`@Transient` pour l'exclure).
- `IDENTITY` : Oracle fournit la clé, et l'`INSERT` part dès `persist`.
- `LocalDate` sans annotation ; énumérations en `@Enumerated(EnumType.STRING)` ; objets valeur avec un `AttributeConverter`.
- En mode `validate`, `length`, `unique` et `nullable` ne vérifient rien : c'est la base qui protège.
</div>

# L'EntityManager et le cycle de vie {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre le **contexte de persistance** : un objet par ligne ;
- voir Hibernate détecter les modifications sans `update()` ;
- distinguer `flush` et `commit` ;
- détacher, fusionner (`merge`) et supprimer (`remove`) ;
- éviter le piège d'`equals` et `hashCode`.
</div>

<div class="box clair" markdown="1">
En clair

L'`EntityManager` n'est pas un simple « exécuteur de requêtes » : il **garde en mémoire** les entités qu'il a lues ou enregistrées, dans son **contexte de persistance**. Il les surveille ; à la fin de la transaction, il compare chaque objet à ce qu'il avait lu, et envoie lui-même les `UPDATE` nécessaires.
</div>

## Les quatre états d'une entité

| État | Situation | Exemple |
|---|---|---|
| **nouveau** (*transient*) | créé avec `new`, inconnu de l'`EntityManager` | `new Livre(…)` |
| **géré** (*managed*) | dans le contexte de persistance : surveillé | après `persist` ou `find` |
| **détaché** (*detached*) | a été géré, mais le contexte est fermé ou l'a oublié | après la fin de `callInTransaction` |
| **supprimé** (*removed*) | `remove` a été appelé ; `DELETE` au prochain flush | après `remove` |

## Un objet par ligne

```java
@Test
void unSeulObjetParLigneDansUnContexte() {
    emf().runInTransaction(em -> {
        Livre a = em.find(Livre.class, 1L);
        Livre b = em.find(Livre.class, 1L);

        assertSame(a, b);
    });
    assertEquals(1, nombreDe("select")); // le second find n'interroge pas la base
}
```

Le second `find` ne va pas en base : le livre 1 est déjà dans le contexte, et l'`EntityManager` rend **le même objet** (`assertSame`). Le journal ne compte qu'un seul `select`. Dans un même contexte, une ligne n'a jamais deux objets : c'est ce qui rend les modifications cohérentes.

## La détection des modifications

```java
@Test
void lesModificationsSontDetectees() {
    emf().runInTransaction(em -> {
        Livre candide = em.find(Livre.class, 3L);
        candide.changerTitre("Candide ou l'Optimisme"); // aucun appel à save() ni à update()
    });
    JournalSql.enregistrer("ch02-detection");

    Livre relu = emf().callInTransaction(em -> em.find(Livre.class, 3L));
    assertEquals("Candide ou l'Optimisme", relu.titre());
    assertEquals(1, relu.version()); // @Version a augmenté
    assertEquals(1, nombreDe("update"));
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select l1_0.id,l1_0.annee,l1_0.auteur,l1_0.genre,l1_0.isbn,l1_0.titre,l1_0.version
  from livre l1_0
  where l1_0.id=?
update livre set annee=?,auteur=?,genre=?,isbn=?,titre=?,version=?
  where id=? and version=?
```

Aucun appel à `save` ou `update` : à la fin de la transaction, Hibernate compare le livre géré à la copie qu'il avait gardée au moment du `find`, voit que le titre a changé, et écrit l'`UPDATE`. On appelle cela la **détection automatique des modifications** (*dirty checking*). Deux détails de la requête : Hibernate réécrit **toutes** les colonnes (c'est son comportement par défaut, qui permet de réutiliser la même requête préparée), et la condition `and version=?` vient du `@Version` (chapitre 6), qui passe de 0 à 1.

## `flush` n'est pas `commit`

Envoyer les modifications à la base s'appelle **flush** ; les rendre définitives s'appelle **commit**. Hibernate fait un flush à la fin de la transaction, mais aussi **avant une requête** dont le résultat pourrait dépendre de modifications en attente :

```java
@Test
void flushNEstPasCommit() {
    EntityManager em = emf().createEntityManager();
    try {
        em.getTransaction().begin();
        em.find(Livre.class, 3L).changerTitre("Candide ou l'Optimisme");

        // Avant la requête, Hibernate envoie l'UPDATE (flush automatique)
        String vu = em.createQuery("select l.titre from Livre l where l.id = 3", String.class)
                      .getSingleResult();
        assertEquals("Candide ou l'Optimisme", vu);

        em.getTransaction().rollback(); // ... mais l'UPDATE n'est pas validé
    } finally {
        em.close();
    }
    JournalSql.enregistrer("ch02-flush");

    Livre relu = emf().callInTransaction(e -> e.find(Livre.class, 3L));
    assertEquals("Candide", relu.titre());
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select l1_0.id,l1_0.annee,l1_0.auteur,l1_0.genre,l1_0.isbn,l1_0.titre,l1_0.version
  from livre l1_0
  where l1_0.id=?
update livre set annee=?,auteur=?,genre=?,isbn=?,titre=?,version=?
  where id=? and version=?
select l1_0.titre
  from livre l1_0
  where l1_0.id=3
```

L'`UPDATE` part **avant** la requête JPQL, qui voit donc le nouveau titre. Mais la transaction est ensuite annulée (`rollback`) : relu dans une autre transaction, le livre s'appelle toujours « Candide ». Le flush a envoyé l'ordre à Oracle ; seul le commit l'aurait validé.

## Détacher et fusionner

Quand `callInTransaction` se termine, son `EntityManager` est fermé : les entités qu'il a rendues sont **détachées**. On peut encore les lire et les modifier, mais plus personne ne les surveille. Pour enregistrer une modification faite sur un objet détaché, on le **fusionne** dans un nouveau contexte :

```java
@Test
void detacherPuisFusionner() {
    Livre detache = emf().callInTransaction(em -> em.find(Livre.class, 3L));
    detache.changerTitre("Candide ou l'Optimisme"); // hors contexte : rien n'est envoyé

    Livre gere = emf().callInTransaction(em -> {
        Livre copie = em.merge(detache);
        assertTrue(em.contains(copie));
        assertFalse(em.contains(detache));
        return copie;
    });

    assertNotSame(detache, gere);
    assertEquals("Candide ou l'Optimisme",
            emf().callInTransaction(em -> em.find(Livre.class, 3L)).titre());
}
```

`merge` ne rattache pas l'objet détaché : il charge (ou retrouve) l'objet géré de même clé, **recopie** dedans l'état de l'objet détaché, et rend l'objet **géré**. Le test le montre : `em.contains(copie)` est vrai, `em.contains(detache)` est faux, et les deux objets sont différents. Toujours continuer avec le résultat de `merge`, jamais avec l'objet passé en argument.

Enfin, `remove` supprime une entité **gérée** : le test `supprimer` retire « Les Fleurs du mal » (livre 11), que `find` ne retrouve plus ensuite.

<div class="box piege" markdown="1">
Piège : `equals` et `hashCode`

Un même contexte garantit un objet par ligne ; **deux** contextes donnent deux objets différents pour la même ligne.

```java
@Test
void piegeEqualsHashCode() {
    Exemplaire a = emf().callInTransaction(em -> em.find(Exemplaire.class, 3L));
    Exemplaire b = emf().callInTransaction(em -> em.find(Exemplaire.class, 3L));

    Set<Exemplaire> ensemble = new HashSet<>(List.of(a, b));

    assertEquals(a.id(), b.id());
    assertEquals(2, ensemble.size());
}
```

`Exemplaire` ne redéfinit pas `equals` : deux exemplaires sont égaux seulement s'ils sont le même objet. L'ensemble contient donc **deux fois** GER-001. Si vous rangez des entités détachées dans un `Set` ou une `Map`, redéfinissez `equals` et `hashCode` sur une **clé naturelle** stable (le code-barre, l'ISBN), pas sur l'`id` : un objet nouveau n'a pas encore d'`id`, et son `hashCode` changerait après `persist`.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Observer le contexte

1. Lancez `mvn test -Dtest=CycleDeVieTest` et ouvrez `sorties/ch02-detection.txt` et `ch02-flush.txt`.
2. Dans `lesModificationsSontDetectees`, appelez `changerTitre` deux fois de suite avec deux titres différents. Combien d'`UPDATE` partent ? Pourquoi ?
3. Dans `flushNEstPasCommit`, remplacez `rollback()` par `commit()` : quelle assertion échoue ? Remettez `rollback()`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Donnez l'état (nouveau, géré, détaché, supprimé) de `lion` à chaque ligne du test `persisterUnLivre` (chapitre 1).
2. ★ Pourquoi le second `find` du test `unSeulObjetParLigne` n'envoie-t-il aucune requête ?
3. ★★ Dans une transaction, on lit Candide, on change son titre, puis on appelle `em.detach(candide)` avant la fin. Le titre est-il modifié en base ? Vérifiez-le par un test.
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★★ — Un `equals` pour l'exemplaire

Proposez `equals` et `hashCode` pour `Exemplaire`, fondés sur le code-barre. Que deviendrait alors le résultat du test `piegeEqualsHashCode` ? Pourquoi ne faut-il pas utiliser l'`id` ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Le contexte de persistance garde un objet par ligne ; `find` le consulte avant d'aller en base.
- Une entité gérée modifiée est enregistrée **toute seule** au flush : pas de `save`, pas d'`update`.
- Flush : envoyer à la base ; commit : valider. Hibernate flushe avant les requêtes concernées.
- `merge` recopie un objet détaché dans un objet géré et rend ce dernier.
- Entités dans un `Set` : `equals` et `hashCode` sur une clé naturelle.
</div>

# Les relations {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- mapper une clé étrangère avec `@ManyToOne` et la liste inverse avec `@OneToMany(mappedBy)` ;
- comprendre le **côté propriétaire** d'une relation ;
- traduire la composition du tome UML : cascade et `orphanRemoval` ;
- mapper les rôles avec `@OneToOne`.
</div>

<div class="box clair" markdown="1">
En clair

En base, une relation est **une colonne** : `exemplaire.livre_id`. En Java, elle peut être vue des deux côtés : l'exemplaire connaît son livre, et le livre connaît la liste de ses exemplaires. JPA doit savoir lequel des deux côtés commande la colonne ; l'autre n'est qu'un reflet.
</div>

## De l'exemplaire vers le livre : `@ManyToOne`

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "livre_id")
private Livre livre;
```

Plusieurs exemplaires (*many*) pour un livre (*one*) : `@ManyToOne`. `@JoinColumn(name = "livre_id")` nomme la clé étrangère ; `optional = false` dit qu'un exemplaire a toujours un livre ; `fetch = FetchType.LAZY` est expliqué au chapitre 4. Le test `manyToOne` lit l'exemplaire 3 et suit la référence : `livre().titre()` vaut « Germinal ».

## Du livre vers ses exemplaires : `@OneToMany`

```java
// Composition : le livre crée et possède ses exemplaires.
@OneToMany(mappedBy = "livre", cascade = CascadeType.ALL, orphanRemoval = true)
@OrderBy("codeBarre")
private List<Exemplaire> exemplaires = new ArrayList<>();
```

Aucune colonne dans `livre` ne contient les exemplaires : la liste est le **reflet** de la colonne `exemplaire.livre_id`. `mappedBy = "livre"` le dit : « cette relation est déjà décrite par l'attribut `livre` de `Exemplaire` ». `@OrderBy("codeBarre")` trie la liste : celle de Germinal contient GER-001, GER-002, GER-003, dans cet ordre (test `oneToManyTriee`).

<div class="box piege" markdown="1">
Piège : le côté propriétaire

Le côté qui porte `@JoinColumn` (ici `Exemplaire.livre`) est le **propriétaire** : c'est lui, et lui seul, qu'Hibernate lit pour écrire `livre_id`. Le côté `mappedBy` est ignoré à l'écriture. Ajouter un exemplaire à la liste d'un livre sans renseigner `exemplaire.livre` n'enregistre donc **rien**. C'est pourquoi le constructeur d'`Exemplaire` n'est pas public : seul `Livre.ajouterExemplaire` crée un exemplaire, et il remplit les deux côtés à la fois.
</div>

```java
public Exemplaire ajouterExemplaire(String codeBarre) {
    Exemplaire exemplaire = new Exemplaire(this, codeBarre);
    exemplaires.add(exemplaire);
    return exemplaire;
}

public void retirerExemplaire(Exemplaire exemplaire) {
    exemplaires.remove(exemplaire);
}
```

## La composition : cascade et `orphanRemoval`

Le tome UML a fait du lien livre–exemplaires une **composition** : l'exemplaire n'existe pas sans son livre. `cascade = CascadeType.ALL` propage au livre les opérations faites sur ses exemplaires : un seul `persist` suffit pour un livre et ses exemplaires.

```java
@Test
void persisterEnCascade() {
    Livre lion = new Livre(new Isbn("9782070612758"), "Le Lion", "Joseph Kessel", "roman", 1958);
    lion.ajouterExemplaire("LIO-001");
    lion.ajouterExemplaire("LIO-002");

    emf().runInTransaction(em -> em.persist(lion)); // un seul persist

    assertNotNull(lion.exemplaires().get(1).id());
    assertEquals(3, nombreDe("insert"));
    JournalSql.enregistrer("ch03-cascade");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
insert into livre (annee,auteur,genre,isbn,titre,version,id)
  values (?,?,?,?,?,?,default)
insert into exemplaire (code_barre,livre_id,id)
  values (?,?,default)
insert into exemplaire (code_barre,livre_id,id)
  values (?,?,default)
```

Trois `INSERT` pour un `persist` : le livre d'abord (il faut sa clé), puis ses deux exemplaires, avec `livre_id` renseigné. La suppression suit le même chemin :

```java
@Test
void supprimerUnLivreSupprimeSesExemplaires() {
    emf().runInTransaction(em -> em.remove(em.find(Livre.class, 10L))); // Les Contes d'Amadou Koumba
    JournalSql.enregistrer("ch03-remove-cascade");

    assertEquals(2, nombreDe("delete")); // l'exemplaire, puis le livre
    assertNull(emf().callInTransaction(em -> em.find(Exemplaire.class, 15L)));
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select l1_0.id,l1_0.annee,l1_0.auteur,l1_0.genre,l1_0.isbn,l1_0.titre,l1_0.version
  from livre l1_0
  where l1_0.id=?
select e1_0.livre_id,e1_0.id,e1_0.code_barre
  from exemplaire e1_0
  where e1_0.livre_id=?
  order by e1_0.code_barre
delete
  from exemplaire
  where id=?
delete
  from livre
  where id=? and version=?
```

Hibernate charge la liste des exemplaires, les supprime un par un, puis supprime le livre (en vérifiant sa version). Le tome SQL avait déjà mis `ON DELETE CASCADE` sur la clé étrangère : ici, Hibernate fait le travail lui-même, côté Java, et la règle de la base reste un filet de sécurité.

`orphanRemoval = true` va plus loin : un exemplaire **retiré de la liste** est supprimé de la base, sans `remove`.

```java
@Test
void orphelinSupprime() {
    emf().runInTransaction(em -> {
        Livre enfantNoir = em.find(Livre.class, 7L);
        Exemplaire enf002 = enfantNoir.exemplaires().get(1);
        enfantNoir.retirerExemplaire(enf002); // retiré de la liste : supprimé de la base
    });

    assertNull(emf().callInTransaction(em -> em.find(Exemplaire.class, 12L)));
    assertEquals(1, nombreDe("delete"));
}
```

ENF-002 (exemplaire 12), retiré de la liste de L'Enfant noir, a disparu : un seul `DELETE` est parti.

## Les rôles : `@OneToOne`

```java
@OneToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "personne_id", unique = true)
private Personne personne;
```

Un membre est **une** personne, et une personne est **au plus une fois** membre : `@OneToOne`, avec une clé étrangère unique (`membre_personne_uk` dans le tome SQL). `Bibliothecaire` a la même relation. Awa Koné joue les deux rôles :

```java
@Test
void unePersonneDeuxRoles() {
    emf().runInTransaction(em -> {
        Membre membre = em.find(Membre.class, 1L);
        Bibliothecaire bibliothecaire = em.find(Bibliothecaire.class, 2L);

        assertSame(membre.personne(), bibliothecaire.personne());
        assertEquals("Awa Koné", bibliothecaire.personne().nom());
    });
}
```

Le membre 1 et la bibliothécaire 2 désignent **le même objet** `Personne` : un objet par ligne, même à travers deux relations.

<div class="box tp" markdown="1">
TP guidé 3 — Suivre les cascades

1. Lancez `mvn test -Dtest=RelationsTest` et lisez `ch03-cascade.txt` et `ch03-remove-cascade.txt`.
2. Retirez `cascade = CascadeType.ALL` de `Livre.exemplaires` et relancez `persisterEnCascade` : combien d'`INSERT` partent, et quelle assertion échoue ? Remettez la cascade.
3. Retirez `orphanRemoval = true` et relancez `orphelinSupprime` : que devient ENF-002 ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Dans la relation livre–exemplaires, quel est le côté propriétaire ? À quoi le reconnaît-on ?
2. ★★ Dans une transaction, on lit le livre 12 (Cahier d'un retour au pays natal) et on lui ajoute l'exemplaire `CAH-002`, sans appeler `persist`. L'exemplaire est-il enregistré ? Vérifiez en comptant ses exemplaires.
3. ★★ Pourquoi le constructeur d'`Exemplaire` n'est-il pas public ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★★ — Supprimer un livre emprunté

Essayez de supprimer Germinal (livre 2) avec `em.remove`. La cascade supprime-t-elle ses exemplaires ? Qui refuse, et avec quel message ? Écrivez le test.
</div>

<div class="box retenir" markdown="1">
À retenir

- `@ManyToOne` + `@JoinColumn` : la clé étrangère ; `@OneToMany(mappedBy = …)` : son reflet.
- Seul le côté propriétaire (celui qui a la colonne) est écrit en base : remplissez toujours les deux côtés, dans une seule méthode.
- Composition : `cascade = CascadeType.ALL` et `orphanRemoval = true`.
- Un rôle 0..1 : `@OneToOne` sur une clé étrangère unique.
</div>

# Le chargement : LAZY, N+1 et JOIN FETCH {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre le chargement paresseux (`LAZY`) et immédiat (`EAGER`) ;
- reconnaître et mesurer le problème **N+1** ;
- le corriger avec `JOIN FETCH` ou un graphe d'entités ;
- comprendre la `LazyInitializationException`.
</div>

<div class="box clair" markdown="1">
En clair

Quand on lit un emprunt, faut-il lire aussi son membre, la personne du membre, l'exemplaire, le livre de l'exemplaire, ses autres exemplaires… ? Tout charger serait ruineux ; ne rien charger oblige à revenir en base plus tard. JPA laisse choisir, relation par relation, et c'est la source de la moitié des lenteurs des applications JPA.
</div>

## LAZY et EAGER

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "exemplaire_id")
private Exemplaire exemplaire;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "membre_id")
private Membre membre;
```

| Relation | Par défaut dans JPA | Dans ce livre |
|---|---|---|
| `@ManyToOne`, `@OneToOne` | `EAGER` : chargée tout de suite | `LAZY`, toujours |
| `@OneToMany`, `@ManyToMany` | `LAZY` : chargée au premier accès | `LAZY` |

Une relation `LAZY` n'est chargée que lorsqu'on s'en sert. À la place du membre, l'emprunt contient un **mandataire** (*proxy*) : un objet de la bonne classe, qui connaît seulement la clé, et qui ira chercher le reste au premier appel de méthode.

```java
@Test
void lazyNeChargeRienDAvance() {
    emf().runInTransaction(em -> {
        Emprunt emprunt = em.find(Emprunt.class, 7L);

        assertFalse(emf().getPersistenceUnitUtil().isLoaded(emprunt, "membre"));
    });
    assertEquals(1, nombreDe("select"));
}
```

`PersistenceUnitUtil.isLoaded` le confirme : après `find`, le membre n'est pas chargé, et une seule requête est partie.

<div class="box piege" markdown="1">
Piège : `@ManyToOne` est `EAGER` par défaut

C'est un choix historique de la norme : sans `fetch = FetchType.LAZY`, chaque `@ManyToOne` et chaque `@OneToOne` est chargé **avec** l'entité, et ses propres relations `EAGER` aussi, de proche en proche. Mettez `LAZY` partout, et décidez requête par requête de ce qu'il faut charger (sections suivantes).
</div>

## Le problème N+1

Le bibliothécaire veut le nom des emprunteurs des huit emprunts en cours :

```java
private static final String EN_COURS = "select e from Emprunt e where e.retour is null order by e.id";
```

```java
@Test
void leProblemeNPlusUn() {
    List<String> noms = emf().callInTransaction(em ->
            em.createQuery(EN_COURS, Emprunt.class).getResultList().stream()
              .map(e -> e.membre().personne().nom())
              .toList());

    assertEquals(8, noms.size());
    // 1 requête pour les emprunts, puis 5 membres et 5 personnes, un par un
    assertEquals(11, nombreDe("select"));
    JournalSql.enregistrer("ch04-n-plus-un");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select e1_0.id,e1_0.debut,e1_0.exemplaire_id,e1_0.fin_prevue,e1_0.membre_id,e1_0.retour
  from emprunt e1_0
  where e1_0.retour is null
  order by e1_0.id
select m1_0.id,m1_0.adhesion,m1_0.numero_carte,m1_0.personne_id
  from membre m1_0
  where m1_0.id=?
select p1_0.id,p1_0.email,p1_0.nom
  from personne p1_0
  where p1_0.id=?
select m1_0.id,m1_0.adhesion,m1_0.numero_carte,m1_0.personne_id
  from membre m1_0
  where m1_0.id=?
select p1_0.id,p1_0.email,p1_0.nom
  from personne p1_0
  where p1_0.id=?
select m1_0.id,m1_0.adhesion,m1_0.numero_carte,m1_0.personne_id
  from membre m1_0
  where m1_0.id=?
select p1_0.id,p1_0.email,p1_0.nom
  from personne p1_0
  where p1_0.id=?
select m1_0.id,m1_0.adhesion,m1_0.numero_carte,m1_0.personne_id
  from membre m1_0
  where m1_0.id=?
select p1_0.id,p1_0.email,p1_0.nom
  from personne p1_0
  where p1_0.id=?
select m1_0.id,m1_0.adhesion,m1_0.numero_carte,m1_0.personne_id
  from membre m1_0
  where m1_0.id=?
select p1_0.id,p1_0.email,p1_0.nom
  from personne p1_0
  where p1_0.id=?
```

Une requête pour les emprunts (le « 1 »), puis, en suivant les références, une requête par membre et une par personne (le « N ») : **onze requêtes** au total. Il n'y en a pas seize parce que les huit emprunts n'ont que cinq membres différents, et qu'un membre déjà chargé reste dans le contexte. Rien ne signale ce problème, le résultat est juste ; mais avec mille emprunts, ce seraient des centaines d'allers-retours vers la base.

## `JOIN FETCH`

On dit à la requête ce qu'il faut charger en même temps :

```java
@Test
void joinFetch() {
    List<String> noms = emf().callInTransaction(em -> em.createQuery("""
            select e from Emprunt e
            join fetch e.membre m
            join fetch m.personne
            where e.retour is null
            order by e.id""", Emprunt.class)
            .getResultList().stream()
            .map(e -> e.membre().personne().nom())
            .toList());

    assertEquals(8, noms.size());
    assertEquals(1, nombreDe("select"));
    JournalSql.enregistrer("ch04-join-fetch");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select e1_0.id,e1_0.debut,e1_0.exemplaire_id,e1_0.fin_prevue,e1_0.membre_id,m1_0.id,m1_0.adhesion,m1_0.numero_carte,m1_0.personne_id,p1_0.id,p1_0.email,p1_0.nom,e1_0.retour
  from emprunt e1_0
  join membre m1_0 on m1_0.id=e1_0.membre_id
  join personne p1_0 on p1_0.id=m1_0.personne_id
  where e1_0.retour is null
  order by e1_0.id
```

`join fetch` fait deux choses : une **jointure** SQL, et le **remplissage** des relations avec les colonnes jointes. Une seule requête, et les membres et les personnes sont chargés.

## Le graphe d'entités

Le même résultat s'obtient sans toucher à la requête, en lui joignant un **graphe d'entités** : la liste des relations à charger.

```java
@Test
void grapheDEntites() {
    List<String> noms = emf().callInTransaction(em -> {
        EntityGraph<Emprunt> graphe = em.createEntityGraph(Emprunt.class);
        graphe.addSubgraph("membre", Membre.class).addAttributeNodes("personne");

        return em.createQuery(EN_COURS, Emprunt.class)
                 .setHint("jakarta.persistence.fetchgraph", graphe)
                 .getResultList().stream()
                 .map(e -> e.membre().personne().nom())
                 .toList();
    });

    assertEquals(8, noms.size());
    assertEquals(1, nombreDe("select"));
}
```

L'indication `jakarta.persistence.fetchgraph` fait charger ce que le graphe nomme : ici `membre`, puis `personne` dans le membre. Une seule requête aussi. Le graphe est utile quand la même requête sert à plusieurs écrans qui n'ont pas besoin des mêmes relations.

## La `LazyInitializationException`

```java
@Test
void lazyInitializationException() {
    Livre germinal = emf().callInTransaction(em -> em.find(Livre.class, 2L));
    // la transaction est finie, le contexte fermé : la liste ne peut plus être chargée

    assertThrows(LazyInitializationException.class, () -> germinal.exemplaires().size());
}
```

Germinal est rendu par `callInTransaction`, dont l'`EntityManager` est fermé. Sa liste d'exemplaires n'a jamais été chargée ; au premier accès, il n'y a plus personne pour aller en base, et Hibernate lève une `LazyInitializationException` (classe d'Hibernate). Deux remèdes : charger ce qu'il faut **pendant** la transaction (`JOIN FETCH`, graphe, ou simple accès à la liste avant de sortir), ou ne rendre que les données utiles, dans un record (chapitre 5).

<div class="box tp" markdown="1">
TP guidé 4 — Compter les requêtes

1. Lancez `mvn test -Dtest=ChargementTest` et comparez `ch04-n-plus-un.txt` et `ch04-join-fetch.txt`.
2. Dans `leProblemeNPlusUn`, remplacez `e.membre().personne().nom()` par `e.membre().numeroCarte()`. Combien de requêtes partent maintenant ? Corrigez l'assertion en conséquence, puis remettez le code d'origine.
3. Dans `Emprunt`, retirez `fetch = FetchType.LAZY` de `membre` et relancez `lazyNeChargeRien` : quelle assertion échoue ? Remettez `LAZY`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quel est le mode de chargement par défaut d'un `@ManyToOne` ? D'un `@OneToMany` ? Pourquoi ce livre écrit-il `LAZY` sur toutes les relations ?
2. ★★ Donnez deux façons d'éviter la `LazyInitializationException` du dernier test.
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Exemplaires et titres

Affichez le titre du livre de chacun des 16 exemplaires, d'abord avec `select x from Exemplaire x order by x.id`, puis avec un `join fetch`. Combien de requêtes dans chaque cas ? Expliquez le premier nombre.
</div>

<div class="box retenir" markdown="1">
À retenir

- `LAZY` : un mandataire, chargé au premier accès ; `@ManyToOne` et `@OneToOne` sont `EAGER` par défaut, écrivez `LAZY`.
- N+1 : une requête, puis une par objet suivi. Il se mesure ; il ne se voit pas dans le résultat.
- `join fetch` ou un graphe d'entités chargent les relations dans la même requête.
- Hors transaction, une relation non chargée lève `LazyInitializationException`.
</div>

# Interroger : JPQL, Criteria et SQL natif {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire des requêtes JPQL avec des paramètres nommés ;
- rendre des résultats dans un record plutôt que des entités ;
- regrouper, paginer ;
- construire une requête à critères facultatifs avec l'API Criteria ;
- revenir au SQL d'Oracle quand il le faut.
</div>

<div class="box clair" markdown="1">
En clair

**JPQL** ressemble à SQL, mais parle **d'entités et d'attributs**, pas de tables et de colonnes : `select l.titre from Livre l`, où `Livre` est la classe et `titre` l'attribut. Hibernate traduit en SQL Oracle. On garde ainsi tout ce qu'on a appris dans le tome SQL (filtrer, joindre, regrouper) sans quitter le modèle objet.
</div>

## Paramètres nommés

```java
@Test
void parametreNomme() {
    List<String> titres = emf().callInTransaction(em -> em.createQuery("""
            select l.titre from Livre l
            where l.auteur = :auteur
            order by l.annee""", String.class)
            .setParameter("auteur", "Albert Camus")
            .getResultList());

    assertEquals(List.of("L'Étranger", "La Peste"), titres);
    JournalSql.enregistrer("ch05-parametre");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select l1_0.titre
  from livre l1_0
  where l1_0.auteur=?
  order by l1_0.annee
```

`:auteur` est un **paramètre nommé**, rempli par `setParameter`. Dans le SQL, il devient un `?` et la valeur voyage à part. Ne construisez jamais une requête en collant des chaînes (`"… where l.auteur = '" + auteur + "'"`) : une apostrophe dans le nom (`N'Guessan`) casserait la requête, et une valeur malveillante pourrait la détourner (**injection SQL**). Le résultat ici : « L'Étranger » puis « La Peste », par année.

## Projeter dans un record

Pour la liste des relances, on n'a besoin ni d'entités ni de leur suivi, seulement de trois valeurs par ligne. Le record `LigneRetard` les porte :

```java
package fr.exemple.bibliotheque.emprunts;

import java.time.LocalDate;

/** Une ligne de la liste des relances : un résultat de requête, pas une entité. */
public record LigneRetard(String nom, String titre, LocalDate finPrevue) {
}
```

```java
@Test
void projectionDansUnRecord() {
    List<LigneRetard> relances = emf().callInTransaction(em -> em.createQuery("""
            select new fr.exemple.bibliotheque.emprunts.LigneRetard(p.nom, l.titre, e.finPrevue)
            from Emprunt e
            join e.membre m join m.personne p
            join e.exemplaire x join x.livre l
            where e.retour is null and e.finPrevue < :aujourdhui
            order by e.finPrevue""", LigneRetard.class)
            .setParameter("aujourdhui", AUJOURDHUI)
            .getResultList());

    assertEquals(List.of(
            new LigneRetard("Aminata Diallo", "Une si longue lettre", LocalDate.of(2026, 11, 23)),
            new LigneRetard("Awa Koné", "Germinal", LocalDate.of(2026, 12, 1)),
            new LigneRetard("Fatou Traoré", "Le Petit Prince", LocalDate.of(2026, 12, 6))),
            relances);
    JournalSql.enregistrer("ch05-projection");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select p1_0.nom,l1_0.titre,e1_0.fin_prevue
  from emprunt e1_0
  join membre m1_0 on m1_0.id=e1_0.membre_id
  join personne p1_0 on p1_0.id=m1_0.personne_id
  join exemplaire e2_0 on e2_0.id=e1_0.exemplaire_id
  join livre l1_0 on l1_0.id=e2_0.livre_id
  where e1_0.retour is null and e1_0.fin_prevue<?
  order by e1_0.fin_prevue
```

`select new …LigneRetard(…)` appelle le constructeur du record pour chaque ligne (le nom complet de la classe est obligatoire). Les `join` JPQL suivent les **attributs** (`e.membre`, `m.personne`) ; Hibernate en déduit les conditions de jointure. Une seule requête, seulement trois colonnes, et des objets qui ne posent pas de problème de chargement paresseux : c'est souvent la meilleure façon d'alimenter un écran ou une API.

## Regrouper

```java
@Test
void regrouper() {
    List<String> parGenre = emf().callInTransaction(em -> em.createQuery("""
            select l.genre, count(e)
            from Emprunt e join e.exemplaire x join x.livre l
            group by l.genre
            order by l.genre""", Object[].class)
            .getResultList().stream()
            .map(ligne -> ligne[0] + " = " + ligne[1])
            .toList());

    assertEquals(List.of("conte = 3", "poésie = 1", "roman = 11"), parGenre);
}
```

Avec plusieurs valeurs dans le `select`, chaque ligne arrive dans un tableau `Object[]`. Les quinze emprunts se répartissent en 3 contes, 1 recueil de poésie et 11 romans. `having`, `sum`, `avg`, `min`, `max` s'emploient comme dans le tome SQL.

## Paginer

```java
@Test
void paginer() {
    List<String> page2 = emf().callInTransaction(em -> em.createQuery(
            "select l.titre from Livre l order by l.id", String.class)
            .setFirstResult(5) // on saute la page 1
            .setMaxResults(5)  // taille d'une page
            .getResultList());

    assertEquals(List.of("La Peste", "L'Enfant noir", "Les Soleils des indépendances",
            "Une si longue lettre", "Les Contes d'Amadou Koumba"), page2);
    JournalSql.enregistrer("ch05-pagination");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select l1_0.titre
  from livre l1_0
  order by l1_0.id
  offset ? rows
  fetch first ? rows only
```

`setFirstResult` et `setMaxResults` deviennent `offset ? rows fetch first ? rows only`, la syntaxe d'Oracle 12c et plus vue dans le tome SQL : Hibernate écrit le SQL du **dialecte** de la base. La page 2 contient les livres 6 à 10. Paginez toujours sur un ordre **total** (ici la clé) : avec un `order by` sur une colonne non unique, une ligne peut passer d'une page à l'autre.

## Une recherche à critères : l'API Criteria

Un écran de recherche propose des critères facultatifs : genre, année maximale… Écrire une chaîne JPQL pour chaque combinaison serait fastidieux. L'**API Criteria** construit la requête avec des objets Java :

```java
public List<Livre> rechercher(String genre, Integer anneeMax) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Livre> requete = cb.createQuery(Livre.class);
    Root<Livre> livre = requete.from(Livre.class);

    List<Predicate> conditions = new ArrayList<>();
    if (genre != null) {
        conditions.add(cb.equal(livre.get("genre"), genre));
    }
    if (anneeMax != null) {
        conditions.add(cb.le(livre.get("annee"), anneeMax));
    }
    requete.where(conditions.toArray(Predicate[]::new))
           .orderBy(cb.asc(livre.get("annee")));

    return em.createQuery(requete).getResultList();
}
```

```java
@Test
void criteria() {
    List<String> contesAnciens = emf().callInTransaction(em ->
            new RechercheLivres(em).rechercher("conte", 1945).stream().map(Livre::titre).toList());
    List<String> tousLesContes = emf().callInTransaction(em ->
            new RechercheLivres(em).rechercher("conte", null).stream().map(Livre::titre).toList());

    assertEquals(List.of("Candide", "Le Petit Prince"), contesAnciens);
    assertEquals(List.of("Candide", "Le Petit Prince", "Les Contes d'Amadou Koumba"), tousLesContes);
}
```

Seules les conditions remplies entrent dans le `where`. Les contes parus jusqu'en 1945 sont Candide et Le Petit Prince ; sans année, Les Contes d'Amadou Koumba s'ajoutent. Criteria est plus verbeuse que JPQL : réservez-la aux requêtes vraiment dynamiques.

## Le SQL natif

Quand JPQL ne suffit pas (une fonction propre à Oracle, une table sans entité), on écrit du SQL :

```java
@Test
void requeteNative() {
    Number enRetard = emf().callInTransaction(em -> (Number) em.createNativeQuery("""
            SELECT COUNT(*) FROM emprunt
            WHERE retour IS NULL
              AND fin_prevue < (SELECT aujourdhui FROM horloge)""")
            .getSingleResult());

    assertEquals(3, enRetard.intValue());
}
```

`createNativeQuery` envoie le texte tel quel : ce sont les noms des **tables** et des **colonnes**. La table `horloge` n'a pas d'entité ; la requête compte trois emprunts en retard. Le résultat d'un `COUNT(*)` arrive en nombre décimal (un `NUMBER` Oracle), d'où le passage par `Number`.

<div class="box piege" markdown="1">
Piège : JPQL parle d'attributs

`select l from livre l` échoue : en JPQL, c'est `Livre`, le nom de l'**entité**. De même, `e.fin_prevue` n'existe pas, c'est `e.finPrevue`. Inversement, dans une requête native, ce sont les noms des colonnes qu'il faut. Une erreur de nom en JPQL est détectée par Hibernate, avant tout envoi à la base ; en SQL natif, c'est Oracle qui répond.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Requêtes

1. Lancez `mvn test -Dtest=RequetesTest` et comparez chaque requête JPQL au SQL produit dans `sorties/`.
2. Dans `projectionDansUnRecord`, retirez `join m.personne p` et écrivez `m.personne.nom` dans le `select`. Le SQL change-t-il ?
3. Appelez `rechercher(null, null)` : quels livres sortent, dans quel ordre ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi passer l'auteur par `setParameter` plutôt que de l'écrire dans la chaîne de la requête ?
2. ★★ Écrivez la requête JPQL qui donne, pour chaque personne ayant fait au moins trois emprunts, son nom et son nombre d'emprunts, du plus grand au plus petit (puis par nom).
3. ★★ Avec des pages de cinq livres triés par clé, quelle valeur donner à `setFirstResult` pour la page 3 ? Combien de titres contient-elle ?
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★★ — Les livres qui dorment

Listez les titres des livres qui n'ont **jamais** été empruntés, par clé croissante, avec une sous-requête `not exists` en JPQL.
</div>

<div class="box retenir" markdown="1">
À retenir

- JPQL : entités et attributs ; paramètres nommés `:nom`, jamais de concaténation.
- `select new Record(…)` : des résultats légers, sans suivi ni chargement paresseux.
- `setFirstResult` / `setMaxResults` : pagination traduite dans le SQL de la base ; trier sur une clé.
- Criteria pour les requêtes dynamiques ; `createNativeQuery` pour le SQL propre à Oracle.
</div>

# La concurrence : verrous optimiste et pessimiste {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre le problème des **mises à jour perdues** ;
- protéger une entité avec `@Version` (verrouillage optimiste) ;
- verrouiller une ligne avec `PESSIMISTIC_WRITE` ;
- corriger le piège des « deux guichets » du tome SQL.
</div>

<div class="box clair" markdown="1">
En clair

Deux bibliothécaires corrigent le même livre en même temps : chacun lit, modifie, enregistre. Sans précaution, le second écrase le travail du premier sans le savoir. Deux stratégies : **optimiste**, on laisse faire et l'on détecte le conflit au moment d'écrire ; **pessimiste**, on pose un verrou en lisant, et l'autre attend.
</div>

## Deux guichets sans threads

Pour montrer la concurrence de façon reproductible, pas besoin de threads : **deux `EntityManager` ouverts en même temps** utilisent deux connexions, donc deux transactions Oracle distinctes. On les fait agir l'un après l'autre, dans l'ordre qui crée le conflit.

```java
private static final Map<String, Object> SANS_ATTENTE = Map.of("jakarta.persistence.lock.timeout", 0);

private EntityManager guichet1;
private EntityManager guichet2;

@BeforeEach
void ouvrirLesGuichets() {
    guichet1 = emf().createEntityManager();
    guichet2 = emf().createEntityManager();
    guichet1.getTransaction().begin();
    guichet2.getTransaction().begin();
}

@AfterEach
void fermerLesGuichets() {
    for (EntityManager em : new EntityManager[] {guichet1, guichet2}) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
        em.close();
    }
}
```

## Le verrouillage optimiste : `@Version`

```java
@Version // verrouillage optimiste (chapitre 6)
private int version;
```

La colonne `version` a été ajoutée au schéma par `ajouts-jpa.sql` (chapitre 7). À chaque modification, Hibernate l'augmente, et **vérifie** qu'elle n'a pas changé depuis la lecture :

```java
@Test
void verrouOptimiste() {
    Livre vu1 = guichet1.find(Livre.class, 3L); // version 0
    Livre vu2 = guichet2.find(Livre.class, 3L); // version 0 aussi

    vu1.changerTitre("Candide ou l'Optimisme");
    guichet1.getTransaction().commit(); // version 1 en base

    vu2.changerTitre("Candide (édition annotée)");
    RollbackException e = assertThrows(RollbackException.class, () -> guichet2.getTransaction().commit());

    assertInstanceOf(OptimisticLockException.class, e.getCause());
    JournalSql.enregistrer("ch06-optimiste");
    assertEquals("Candide ou l'Optimisme",
            emf().callInTransaction(em -> em.find(Livre.class, 3L)).titre());
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select l1_0.id,l1_0.annee,l1_0.auteur,l1_0.genre,l1_0.isbn,l1_0.titre,l1_0.version
  from livre l1_0
  where l1_0.id=?
select l1_0.id,l1_0.annee,l1_0.auteur,l1_0.genre,l1_0.isbn,l1_0.titre,l1_0.version
  from livre l1_0
  where l1_0.id=?
update livre set annee=?,auteur=?,genre=?,isbn=?,titre=?,version=?
  where id=? and version=?
update livre set annee=?,auteur=?,genre=?,isbn=?,titre=?,version=?
  where id=? and version=?
```

Les deux guichets lisent Candide en version 0. Le premier enregistre : `… where id=? and version=?` avec la version 0 trouve la ligne, et la passe à 1. Le second envoie **la même requête**, toujours avec la version 0 : elle ne trouve plus aucune ligne. Hibernate en conclut que quelqu'un est passé avant, annule la transaction, et `commit` lève une `RollbackException` dont la cause est une `OptimisticLockException`. Le titre du premier guichet est conservé.

Le verrouillage optimiste ne bloque personne : il convient quand les conflits sont **rares**, comme la correction d'une fiche de catalogue. En cas de conflit, l'application recharge la fiche et prévient l'utilisateur.

## Le verrouillage pessimiste

Quand le conflit est probable, ou qu'on ne veut pas le découvrir trop tard, on verrouille la ligne dès la lecture :

```java
@Test
void verrouPessimiste() {
    guichet1.find(Membre.class, 1L, LockModeType.PESSIMISTIC_WRITE);

    assertThrows(LockTimeoutException.class,
            () -> guichet2.find(Membre.class, 1L, LockModeType.PESSIMISTIC_WRITE, SANS_ATTENTE));
    JournalSql.enregistrer("ch06-pessimiste");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select m1_0.id,m1_0.adhesion,m1_0.numero_carte,m1_0.personne_id
  from membre m1_0
  where m1_0.id=?
  for update  of m1_0.id
select m1_0.id,m1_0.adhesion,m1_0.numero_carte,m1_0.personne_id
  from membre m1_0
  where m1_0.id=?
  for update  of m1_0.id nowait
```

`PESSIMISTIC_WRITE` ajoute `for update` : Oracle verrouille la ligne du membre jusqu'à la fin de la transaction du premier guichet. Le second guichet demande le même verrou avec un délai d'attente de 0 (`jakarta.persistence.lock.timeout`), qu'Hibernate traduit par `nowait` : au lieu d'attendre, Oracle répond aussitôt `ORA-00054` (« ressource occupée »), et JPA lève une `LockTimeoutException`. Sans ce délai, le second guichet attendrait que le premier ait fini.

## Les deux guichets du tome SQL

Le tome SQL (chapitre 8) a laissé un piège ouvert : deux sessions qui empruntent pour le même membre au même instant comptent chacune deux emprunts en cours, acceptent chacune le leur, et le membre en a quatre. Le remède annoncé : verrouiller la ligne du membre. C'est ce que fait la première ligne de `ServiceEmprunt.emprunter` :

```java
public Emprunt emprunter(long membreId, long livreId) {
    // Verrou sur le membre : deux guichets ne peuvent pas dépasser la limite ensemble.
    Membre membre = em.find(Membre.class, membreId, LockModeType.PESSIMISTIC_WRITE);
    Livre livre = em.find(Livre.class, livreId);

    long enCours = em.createQuery("""
            select count(e) from Emprunt e
            where e.membre = :membre and e.retour is null""", Long.class)
            .setParameter("membre", membre)
            .getSingleResult();
    if (enCours >= MAX_EMPRUNTS) {
        throw new EmpruntImpossibleException("limite de " + MAX_EMPRUNTS + " emprunts atteinte");
    }
```

```java
/** Le piège « deux guichets » du tome SQL : le second guichet attend que le premier ait fini. */
@Test
void deuxGuichetsPourUnMembre() {
    guichet2.setProperty("jakarta.persistence.lock.timeout", 0);
    ServiceEmprunt service1 = new ServiceEmprunt(guichet1, HORLOGE);
    ServiceEmprunt service2 = new ServiceEmprunt(guichet2, HORLOGE);

    service1.emprunter(1L, 1L); // Awa : 3e emprunt, pas encore validé

    assertThrows(LockTimeoutException.class, () -> service2.emprunter(1L, 4L));
}
```

Le premier guichet prête un troisième livre à Awa Koné, sans encore valider. Le second, qui veut lui prêter Le Petit Prince, bute sur le verrou du membre : avec un délai de 0, il échoue tout de suite. Avec le délai par défaut, il attendrait la fin du premier ; il compterait alors trois emprunts et refuserait le quatrième. La limite tient.

<div class="box piege" markdown="1">
Piège : verrouiller la bonne ligne

Verrouiller les **exemplaires** n'aurait rien réglé : les deux guichets prêtent des exemplaires différents. La règle porte sur le **membre** (« trois emprunts au plus »), c'est donc la ligne du membre qu'il faut verrouiller. Cherchez toujours quelle donnée la règle protège.
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Provoquer les conflits

1. Lancez `mvn test -Dtest=ConcurrenceTest` et lisez `ch06-optimiste.txt` et `ch06-pessimiste.txt`.
2. Dans `verrouOptimiste`, faites valider le second guichet **avant** que le premier ne modifie le titre. Que se passe-t-il ?
3. Dans `ServiceEmprunt`, remplacez la lecture verrouillée du membre par un simple `em.find(Membre.class, membreId)`, relancez `deuxGuichetsPourUnMembre` et expliquez le résultat. Remettez le verrou.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi un verrou optimiste suffit-il pour corriger la fiche d'un livre, alors qu'il faut un verrou pessimiste pour la limite d'emprunts ?
2. ★★ Que doit faire une application qui reçoit une `OptimisticLockException` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★★ — Sans le verrou

Sans le verrou sur le membre, déroulez pas à pas le test `deuxGuichetsPourUnMembre` jusqu'aux deux validations : combien d'emprunts en cours compte chaque guichet ? Quel exemplaire prête le second ? L'index unique `emprunt_un_en_cours_ux` du tome SQL l'empêche-t-il ? Combien d'emprunts Awa a-t-elle à la fin ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Optimiste : `@Version` ; `update … where version = ?` ; conflit détecté à l'écriture (`OptimisticLockException`).
- Pessimiste : `PESSIMISTIC_WRITE` → `select … for update` ; les autres attendent, ou échouent avec un délai de 0 (`nowait`).
- Optimiste quand les conflits sont rares ; pessimiste quand une règle doit tenir à coup sûr.
- Verrouiller la ligne que la règle protège.
</div>

# Réutiliser la base : vue, procédure, fonction et trigger {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire une vue comme une entité en lecture seule ;
- appeler une procédure stockée et une fonction PL/SQL ;
- comprendre ce qui se passe quand un trigger modifie une ligne dans le dos d'Hibernate.
</div>

<div class="box clair" markdown="1">
En clair

Une base d'entreprise a souvent une vie avant l'application Java : vues, procédures, triggers. JPA ne demande pas de tout réécrire. On peut lire une vue, appeler une procédure et cohabiter avec un trigger, à condition de savoir ce qu'Hibernate voit et ce qu'il ne voit pas.
</div>

## Ce que le livre ajoute au schéma

```sql
-- Ajouts du tome JPA au schéma du tome SQL, à exécuter après schema.sql et donnees.sql.

-- 1. Une colonne de version, pour le verrouillage optimiste (chapitre 6).
ALTER TABLE livre ADD version NUMBER(10) DEFAULT 0 NOT NULL;

-- 2. La vue du tome SQL (chapitre 7) : l'état calculé de chaque emprunt.
CREATE OR REPLACE VIEW emprunt_etat AS
SELECT e.id, e.exemplaire_id, e.membre_id, e.debut, e.fin_prevue, e.retour,
       CASE
           WHEN e.retour IS NOT NULL        THEN 'RENDU'
           WHEN e.fin_prevue < h.aujourdhui THEN 'EN_RETARD'
           ELSE 'EN_COURS'
       END AS etat,
       GREATEST(0, NVL(e.retour, h.aujourdhui) - e.fin_prevue) AS jours_retard
FROM emprunt e CROSS JOIN horloge h;
```

La vue `emprunt_etat` est celle du tome SQL (chapitre 7) : l'état de chaque emprunt, calculé à partir des dates et de l'horloge. Comme elle est mappée par Hibernate, elle fait partie de la remise à zéro commune à tous les tests, avec la colonne `version` du chapitre 6.

## Une entité sur une vue

```java
/** La vue emprunt_etat du tome SQL, lue comme une entité en lecture seule. */
@Entity
@Immutable
@Table(name = "emprunt_etat")
public class EmpruntEtat {

    @Id
    private Long id;

    @Column(name = "membre_id")
    private Long membreId;

    @Column(name = "fin_prevue")
    private LocalDate finPrevue;

    @Enumerated(EnumType.STRING)
    private EtatEmprunt etat;

    @Column(name = "jours_retard")
    private Long joursRetard;
```

Pour Hibernate, une vue est une table comme une autre : `@Table(name = "emprunt_etat")`. `@Immutable` (annotation d'Hibernate) dit qu'on ne la modifie jamais : Hibernate ne cherche pas de modifications et n'écrit jamais d'`UPDATE`. L'énumération `EtatEmprunt` sert à la fois à la méthode Java `Emprunt.etat` et à la colonne calculée par Oracle.

```java
@Test
void entiteSurUneVue() {
    List<String> retards = emf().callInTransaction(em -> em.createQuery("""
            select e from EmpruntEtat e
            where e.etat = :etat
            order by e.id""", EmpruntEtat.class)
            .setParameter("etat", EtatEmprunt.EN_RETARD)
            .getResultList().stream()
            .map(e -> e.id() + " : " + e.joursRetard() + " j")
            .toList());

    assertEquals(List.of("7 : 17 j", "8 : 9 j", "9 : 4 j"), retards);
}
```

Les trois emprunts en retard du 10 décembre : 7 (17 jours), 8 (9 jours) et 9 (4 jours), les mêmes que dans le tome SQL.

## La procédure `emprunter`

Les objets PL/SQL du tome SQL sont dans `plsql-tome-sql.sql`. Ils ne sont créés **que** pour les tests de ce chapitre :

```java
@Override
protected List<String> blocsSupplementaires() {
    return blocs("plsql-tome-sql.sql"); // seulement ici : sinon la règle du trigger s'appliquerait deux fois
}
```

En effet, le trigger met à jour les réservations quand un exemplaire est rendu ; or `ServiceReservation` (chapitre 8) fait la même chose en Java. Avec les deux, la règle s'appliquerait deux fois.

```java
@Test
void appelerUneProcedure() {
    emf().runInTransaction(em -> {
        StoredProcedureQuery emprunter = em.createStoredProcedureQuery("emprunter");
        emprunter.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        emprunter.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
        emprunter.setParameter(1, 6L); // Moussa Bamba
        emprunter.setParameter(2, 1L); // L'Étranger
        emprunter.execute();
    });
    JournalSql.enregistrer("ch07-procedure");

    Emprunt nouveau = emf().callInTransaction(em -> em.createQuery(
            "select e from Emprunt e join fetch e.exemplaire where e.membre.id = 6", Emprunt.class)
            .getSingleResult());
    assertEquals("ETR-001", nouveau.exemplaire().codeBarre());
    assertEquals(LocalDate.of(2026, 12, 31), nouveau.finPrevue());
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
{call emprunter(?,?)}
```

`createStoredProcedureQuery` décrit l'appel : les paramètres, par position, leur type et leur sens (`IN`). Hibernate envoie l'appel JDBC standard `{call emprunter(?,?)}`. Moussa Bamba emprunte L'Étranger : la procédure choisit ETR-001, retour prévu le 31 décembre, comme au tome SQL.

Les erreurs de la procédure remontent jusqu'à Java :

```java
@Test
void lErreurDeLaProcedureRemonte() {
    RuntimeException e = assertThrows(RuntimeException.class, () -> emf().runInTransaction(em -> {
        StoredProcedureQuery emprunter = em.createStoredProcedureQuery("emprunter");
        emprunter.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        emprunter.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
        emprunter.setParameter(1, 6L);
        emprunter.setParameter(2, 2L); // Germinal : les trois exemplaires sont sortis
        emprunter.execute();
    }));

    assertTrue(racine(e).getMessage().startsWith("ORA-20002: aucun exemplaire disponible de Germinal"),
            racine(e).getMessage());
}
```

Le `RAISE_APPLICATION_ERROR(-20002, …)` du PL/SQL devient le message `ORA-20002: aucun exemplaire disponible de Germinal`, au bout de la chaîne des causes.

## La fonction `penalite`

```java
@Test
void appelerUneFonction() {
    BigDecimal penalite = emf().callInTransaction(em -> (BigDecimal) em.createNativeQuery(
            "SELECT penalite(jours_retard) FROM emprunt_etat WHERE id = 7")
            .getSingleResult());

    assertEquals(0, new BigDecimal("8.5").compareTo(penalite)); // 17 jours × 0,50
}
```

Une fonction PL/SQL s'appelle dans une requête native, comme dans le tome SQL. L'emprunt 7 a 17 jours de retard : 8,50 € de pénalité, rendus en `BigDecimal`.

## Le trigger et `refresh`

Le trigger `emprunt_rendu_trg` du tome SQL rend disponible la plus ancienne réservation en attente quand un exemplaire revient. Il agit **dans Oracle** ; Hibernate n'en sait rien.

```java
/** Le trigger modifie une ligne dans le dos d'Hibernate : refresh la relit. */
@Test
void triggerPuisRefresh() {
    EntityManager em = emf().createEntityManager();
    try {
        em.getTransaction().begin();
        Reservation zola = em.find(Reservation.class, 1L); // Jean Kouassi attend Germinal

        em.find(Emprunt.class, 12L).rendre(AUJOURDHUI); // GER-001 revient
        em.flush(); // l'UPDATE part, le trigger s'exécute dans Oracle

        assertEquals(EtatReservation.EN_ATTENTE, zola.etat()); // l'objet en mémoire n'a pas bougé
        em.refresh(zola);
        assertEquals(EtatReservation.DISPONIBLE, zola.etat());
        assertEquals(LocalDate.of(2026, 12, 17), zola.limiteRetrait());

        em.getTransaction().rollback();
    } finally {
        em.close();
    }
    JournalSql.enregistrer("ch07-refresh");
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select r1_0.id,r1_0.date_reservation,r1_0.etat,r1_0.limite_retrait,r1_0.livre_id,r1_0.membre_id
  from reservation r1_0
  where r1_0.id=?
select e1_0.id,e1_0.debut,e1_0.exemplaire_id,e1_0.fin_prevue,e1_0.membre_id,e1_0.retour
  from emprunt e1_0
  where e1_0.id=?
update emprunt set debut=?,exemplaire_id=?,fin_prevue=?,membre_id=?,retour=?
  where id=?
select r1_0.id,r1_0.date_reservation,r1_0.etat,r1_0.limite_retrait,r1_0.livre_id,r1_0.membre_id
  from reservation r1_0
  where r1_0.id=?
```

Le journal le montre : Hibernate n'envoie qu'un `UPDATE`, sur `emprunt`. Le trigger modifie la réservation de Jean Kouassi dans la base, mais l'objet `zola`, lu avant, est toujours `EN_ATTENTE` dans le contexte de persistance. `em.refresh(zola)` relit la ligne (dernier `select`) : elle est maintenant `DISPONIBLE`, à retirer avant le 17 décembre.

<div class="box piege" markdown="1">
Piège : ce que le contexte ne voit pas

Le contexte de persistance garde les objets **tels qu'Hibernate les a lus ou écrits**. Un trigger, une procédure, un `UPDATE` natif ou une autre application peuvent changer les lignes sans qu'il le sache. Après une telle opération, relisez ce qui a pu changer avec `refresh`, ou travaillez dans un nouveau contexte.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Base existante

1. Lancez `mvn test -Dtest=BaseExistanteTest` et lisez `ch07-procedure.txt` et `ch07-refresh.txt`.
2. Dans `triggerPuisRefresh`, retirez `em.flush()`. Le test passe-t-il encore ? Pourquoi ?
3. Dans `lErreurDeLaProcedure`, remplacez Germinal (livre 2) par un livre dont un exemplaire est libre, et Moussa par Awa Koné, après lui avoir fait emprunter un troisième livre par la procédure. Quel message obtenez-vous ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ À quoi sert `@Immutable` sur `EmpruntEtat` ?
2. ★★ Calculez, en une requête native, le total des pénalités des emprunts en retard.
3. ★★ Pourquoi `plsql-tome-sql.sql` n'est-il pas joué avant tous les tests ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — Trigger ou Java ?

La règle des réservations existe maintenant deux fois : dans le trigger du tome SQL et dans `ServiceReservation`. Dressez les avantages et les inconvénients de chaque emplacement, et proposez un choix pour la bibliothèque.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une vue se mappe comme une table ; `@Immutable` la protège des écritures.
- `createStoredProcedureQuery` appelle une procédure ; ses erreurs `ORA-20xxx` remontent dans les causes.
- Une fonction PL/SQL s'appelle depuis une requête native.
- Ce qu'un trigger change n'est pas dans le contexte de persistance : `refresh`.
</div>

# Projet de synthèse : les services de la bibliothèque {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relire deux services complets qui réunissent tout le livre ;
- écrire les règles métier en Java, sur la base ;
- tester les cas normaux et les refus.
</div>

<div class="box clair" markdown="1">
En clair

Le tome UML a décrit les règles d'emprunt ; le tome SQL les a écrites en PL/SQL. On les écrit ici en Java, avec JPA : un emprunt choisit le premier exemplaire libre et refuse au-delà de trois emprunts ; un retour rend disponible la plus ancienne réservation en attente. Les services reçoivent l'`EntityManager` et l'horloge : ils s'exécutent dans la transaction de l'appelant.
</div>

## Le service d'emprunt

```java
package fr.exemple.bibliotheque.emprunts;

import fr.exemple.bibliotheque.catalogue.Exemplaire;
import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import fr.exemple.bibliotheque.reservations.ServiceReservation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Les règles d'emprunt du tome UML, cette fois sur la base.
 * Chaque méthode s'exécute dans la transaction de l'appelant.
 */
public class ServiceEmprunt {

    static final int DUREE_JOURS = 21;
    static final int MAX_EMPRUNTS = 3;

    private final EntityManager em;
    private final Clock horloge;
    private final ServiceReservation reservations;

    public ServiceEmprunt(EntityManager em, Clock horloge) {
        this.em = em;
        this.horloge = horloge;
        this.reservations = new ServiceReservation(em);
    }

    public Emprunt emprunter(long membreId, long livreId) {
        // Verrou sur le membre : deux guichets ne peuvent pas dépasser la limite ensemble.
        Membre membre = em.find(Membre.class, membreId, LockModeType.PESSIMISTIC_WRITE);
        Livre livre = em.find(Livre.class, livreId);

        long enCours = em.createQuery("""
                select count(e) from Emprunt e
                where e.membre = :membre and e.retour is null""", Long.class)
                .setParameter("membre", membre)
                .getSingleResult();
        if (enCours >= MAX_EMPRUNTS) {
            throw new EmpruntImpossibleException("limite de " + MAX_EMPRUNTS + " emprunts atteinte");
        }

        List<Exemplaire> libres = em.createQuery("""
                select x from Exemplaire x
                where x.livre = :livre
                  and not exists (select 1 from Emprunt e
                                  where e.exemplaire = x and e.retour is null)
                order by x.codeBarre""", Exemplaire.class)
                .setParameter("livre", livre)
                .setMaxResults(1)
                .getResultList();
        if (libres.isEmpty()) {
            throw new EmpruntImpossibleException("aucun exemplaire disponible de " + livre.titre());
        }

        Emprunt emprunt = new Emprunt(libres.get(0), membre, aujourdhui(), DUREE_JOURS);
        em.persist(emprunt);
        return emprunt;
    }

    public void rendre(long empruntId) {
        Emprunt emprunt = em.find(Emprunt.class, empruntId);
        emprunt.rendre(aujourdhui());
        reservations.exemplaireRendu(emprunt.exemplaire().livre(), aujourdhui());
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
```

Tout le livre est là :

- `find` avec `PESSIMISTIC_WRITE` sur le membre (chapitre 6) ;
- une requête JPQL d'agrégat, puis une sous-requête `not exists`, limitée à un résultat (chapitre 5) ;
- `persist` du nouvel emprunt, dont la clé vient d'`IDENTITY` (chapitre 1) ;
- dans `rendre`, aucune écriture explicite : l'emprunt est géré, `rendre` change sa date de retour, et le flush s'en charge (chapitre 2).

La date du jour vient d'une `Clock` passée au constructeur : en test, c'est l'horloge figée au 10 décembre 2026.

## Le service de réservation

```java
public void exemplaireRendu(Livre livre, LocalDate aujourdhui) {
    em.createQuery("""
            select r from Reservation r
            where r.livre = :livre and r.etat = :enAttente
            order by r.dateReservation""", Reservation.class)
            .setParameter("livre", livre)
            .setParameter("enAttente", EtatReservation.EN_ATTENTE)
            .setMaxResults(1)
            .getResultStream()
            .findFirst()
            .ifPresent(r -> r.exemplaireRevenu(aujourdhui));
}
```

```java
public void exemplaireRevenu(LocalDate aujourdhui) {
    if (etat != EtatReservation.EN_ATTENTE) {
        throw new IllegalStateException("réservation " + etat);
    }
    etat = EtatReservation.DISPONIBLE;
    limiteRetrait = aujourdhui.plusDays(7);
}
```

La règle du trigger, en Java : la plus ancienne réservation en attente du livre passe à `DISPONIBLE`, avec sept jours pour la retirer. La décision est prise par l'entité elle-même (`exemplaireRevenu`), qui refuse de changer d'état si elle n'est pas en attente.

## Les tests

```java
@Test
void emprunter() {
    Emprunt emprunt = emf().callInTransaction(em -> {
        Emprunt e = new ServiceEmprunt(em, HORLOGE).emprunter(6L, 1L); // Moussa, L'Étranger
        e.exemplaire().codeBarre(); // chargé tant que le contexte est ouvert
        return e;
    });

    assertEquals("ETR-001", emprunt.exemplaire().codeBarre());
    assertEquals(LocalDate.of(2026, 12, 31), emprunt.finPrevue());
}
```

Moussa Bamba emprunte L'Étranger : ETR-001, à rendre le 31 décembre. Le code-barre est lu **avant** la fin de la transaction, pendant que le contexte est ouvert.

```java
@Test
void laLimiteDeTroisEmprunts() {
    emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).emprunter(1L, 1L)); // Awa : 3e emprunt

    EmpruntImpossibleException e = assertThrows(EmpruntImpossibleException.class,
            () -> emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).emprunter(1L, 4L)));

    assertEquals("limite de 3 emprunts atteinte", e.getMessage());
}
```

Awa Koné a deux emprunts en cours : le troisième passe, le quatrième est refusé. De même, Germinal, dont les trois exemplaires sont sortis, est refusé avec le message `aucun exemplaire disponible de Germinal` (test `aucunExemplaireDisponible`), et rendre une seconde fois l'emprunt 1 donne `l'emprunt n° 1 est déjà rendu` (test `rendreDeuxFois`). Ce sont les messages de la procédure du tome SQL, sans le code `ORA-`.

```java
@Test
void rendreMetLaPremiereReservationADisposition() {
    emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).rendre(12L)); // GER-001 revient
    JournalSql.enregistrer("ch08-rendre");

    Reservation jean = emf().callInTransaction(em -> em.find(Reservation.class, 1L));
    Reservation koffi = emf().callInTransaction(em -> em.find(Reservation.class, 2L));
    assertEquals(EtatReservation.DISPONIBLE, jean.etat());
    assertEquals(LocalDate.of(2026, 12, 17), jean.limiteRetrait());
    assertEquals(EtatReservation.EN_ATTENTE, koffi.etat()); // il reste dans la file
}
```

<p class="res">SQL envoyé par Hibernate</p>

```sql
select e1_0.id,e1_0.debut,e1_0.exemplaire_id,e1_0.fin_prevue,e1_0.membre_id,e1_0.retour
  from emprunt e1_0
  where e1_0.id=?
select e1_0.id,e1_0.code_barre,e1_0.livre_id
  from exemplaire e1_0
  where e1_0.id=?
select r1_0.id,r1_0.date_reservation,r1_0.etat,r1_0.limite_retrait,r1_0.livre_id,r1_0.membre_id
  from reservation r1_0
  where r1_0.livre_id=? and r1_0.etat=?
  order by r1_0.date_reservation
  fetch first ? rows only
update emprunt set debut=?,exemplaire_id=?,fin_prevue=?,membre_id=?,retour=?
  where id=?
update reservation set date_reservation=?,etat=?,limite_retrait=?,livre_id=?,membre_id=?
  where id=?
```

Le journal raconte le retour : lecture de l'emprunt, de son exemplaire (pour connaître le livre), recherche de la plus ancienne réservation en attente (`fetch first ? rows only`), puis, au flush, les deux `UPDATE`. Jean Kouassi peut venir chercher Germinal jusqu'au 17 décembre ; Koffi Yao attend toujours.

<div class="box piege" markdown="1">
Piège : où mettre la transaction ?

Les services ne commencent ni ne valident de transaction : ils utilisent celle de l'appelant. C'est voulu : un retour et la mise à jour des réservations doivent réussir **ou échouer ensemble**. Dans Quarkus, c'est l'annotation `@Transactional` de la méthode appelante qui jouerait ce rôle ; ici, ce sont `runInTransaction` et `callInTransaction`.
</div>

<div class="box tp" markdown="1">
TP guidé 8 — De bout en bout

1. Lancez `mvn test` : tous les tests du livre passent, sur une base remise à zéro avant chacun.
2. Dans `rendreMetLaPremiereReservationADisposition`, rendez aussi l'emprunt 13 (GER-003) dans la même transaction. Que devient la réservation de Koffi Yao ?
3. Relisez `ch08-rendre.txt` : pourquoi les deux `UPDATE` partent-ils après la recherche de la réservation, et non au moment où `rendre` et `exemplaireRevenu` sont appelés ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi `ServiceEmprunt` reçoit-il une `Clock` au lieu d'appeler `LocalDate.now()` ?
2. ★★ Écrivez un test qui emprunte L'Étranger pour Moussa Bamba, puis le rend le jour même, dans deux transactions. Quel est l'état de l'emprunt, et combien de jours de retard ?
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — Pas d'emprunt en retard

Nouvelle règle : un membre qui a un emprunt en retard ne peut plus emprunter. Où l'ajoutez-vous dans `ServiceEmprunt`, avec quelle requête, et quels tests écrivez-vous ? Quels membres des données de démonstration seraient concernés ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Un service JPA reçoit l'`EntityManager` (et l'horloge) et s'exécute dans la transaction de l'appelant.
- Les règles vont dans les entités (`rendre`, `exemplaireRevenu`) ; le service orchestre et interroge.
- Tester les refus autant que les succès, avec leur message.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés en Java sont dans `CorrigesTest` (et `CorrigesPlsqlTest` pour le chapitre 7) : ils ont été exécutés sur Oracle, et chaque résultat annoncé est vérifié par une assertion. Les réponses marquées « non exécuté » sont des raisonnements. Une requête n'a pas une seule bonne écriture : si la vôtre donne le même résultat, elle est juste.

## Chapitre 0

**Exercice 1** — En Java, le livre **contient** une liste de références vers ses exemplaires, et chaque exemplaire une référence vers son livre : on navigue dans les deux sens. En Oracle, seule la table `exemplaire` porte l'information, dans la colonne `livre_id` ; « les exemplaires d'un livre » est une requête. Autre différence : l'identité d'un objet Java est sa place en mémoire, celle d'une ligne est sa clé primaire.

**Exercice 2** — Sans `@Column(name = "titre")`, Hibernate cherche une colonne `intitule` ; en mode `validate`, il ne la trouve pas et refuse de démarrer, en nommant la table et la colonne manquante. Il suffit d'ajouter `@Column(name = "titre")` pour garder le nouveau nom en Java (non exécuté).

**Exercice 3** — `find` rend `null`, sans exception :

```java
// Chapitre 0, exercice 3
@Test
void ch00LivreIntrouvable() {
    Livre livre = emf().callInTransaction(em -> em.find(Livre.class, 99L));

    assertNull(livre); // pas d'exception : find rend null
}
```

**Mini-projet 0** — Douze livres :

```java
// Chapitre 0, mini-projet
@Test
void ch00CompterLesLivres() {
    long nombre = emf().callInTransaction(em ->
            em.createQuery("select count(l) from Livre l", Long.class).getSingleResult());

    assertEquals(12, nombre);
}
```

## Chapitre 1

**Exercice 1** — JPA crée les objets lus en base avec le constructeur sans argument, puis remplit les attributs ; il l'exige. Il est `protected` pour que le reste du programme ne puisse pas créer un livre vide : il doit passer par le constructeur complet.

**Exercice 2** — Le paramètre est un `Isbn` : JPQL compare des **attributs**, et l'attribut `isbn` est de type `Isbn`. Le convertisseur traduit aussi la valeur du paramètre.

```java
// Chapitre 1, exercice 2
@Test
void ch01ChercherParIsbn() {
    String titre = emf().callInTransaction(em -> em.createQuery(
            "select l.titre from Livre l where l.isbn = :isbn", String.class)
            .setParameter("isbn", new Isbn("9782253004226")) // un Isbn, pas une String
            .getSingleResult());

    assertEquals("Germinal", titre);
}
```

**Exercice 3** — En `ORDINAL`, Hibernate écrirait le rang de la constante (`1` pour `DISPONIBLE`) : la contrainte `reservation_etat_ck` refuserait l'écriture. Et à la lecture, la valeur `'EN_ATTENTE'` n'est pas un rang : la lecture des réservations échouerait (non exécuté).

**Mini-projet 1** — La personne existe déjà : on la lit, et l'on crée seulement le rôle. La première clé fournie par la colonne `IDENTITY` est 100.

```java
// Chapitre 1, mini-projet
@Test
void ch01NouveauMembre() {
    Membre paul = emf().callInTransaction(em -> {
        Personne personne = em.find(Personne.class, 8L); // Paul N'Guessan, sans rôle
        Membre membre = new Membre("C-007", personne, AUJOURDHUI);
        em.persist(membre);
        return membre;
    });

    assertEquals(100L, paul.id());
}
```

## Chapitre 2

**Exercice 1** — `new Livre(…)` : nouveau ; après `em.persist(lion)` : géré (et déjà inséré, à cause d'`IDENTITY`) ; après la fin de `runInTransaction` : détaché. Il n'est jamais supprimé.

**Exercice 2** — Le livre 1 est déjà dans le contexte de persistance depuis le premier `find` : l'`EntityManager` rend l'objet qu'il garde, sans interroger la base.

**Exercice 3** — Non : `detach` retire l'objet du contexte, qui ne le surveille plus ; au flush, il n'y a rien à écrire. Aucun `UPDATE` ne part.

```java
// Chapitre 2, exercice 3
@Test
void ch02DetacherAvantLeCommit() {
    emf().runInTransaction(em -> {
        Livre candide = em.find(Livre.class, 3L);
        candide.changerTitre("Candide ou l'Optimisme");
        em.detach(candide); // le contexte oublie l'objet... et sa modification
    });

    assertEquals("Candide", emf().callInTransaction(em -> em.find(Livre.class, 3L)).titre());
    assertEquals(0, nombreDe("update"));
}
```

**Mini-projet 2** — Deux exemplaires sont égaux si leurs codes-barres le sont : `equals` vérifie que l'autre objet est un `Exemplaire` et compare `codeBarre` ; `hashCode` rend `codeBarre.hashCode()`. Le `Set` du test ne contiendrait plus qu'**un** élément. L'`id` ne convient pas : il vaut `null` tant que l'objet n'est pas enregistré, puis change ; un exemplaire rangé dans un `HashSet` avant `persist` y deviendrait introuvable. Ce corrigé n'est pas appliqué au projet, pour que le test du piège garde son résultat (non exécuté).

## Chapitre 3

**Exercice 1** — `Exemplaire.livre` : c'est l'attribut qui porte `@JoinColumn`, et l'autre côté le désigne par `mappedBy = "livre"`. C'est aussi la table `exemplaire` qui a la colonne.

**Exercice 2** — Oui : le livre est géré, la liste fait partie de son état, et la cascade (`ALL` comprend `PERSIST`) enregistre le nouvel exemplaire au flush. Le livre 12 a ensuite deux exemplaires.

```java
// Chapitre 3, exercice 2
@Test
void ch03AjouterUnExemplaire() {
    // pas de persist : le livre est géré, la cascade s'en charge
    emf().runInTransaction(em -> em.find(Livre.class, 12L).ajouterExemplaire("CAH-002"));

    long nombre = emf().callInTransaction(em -> em.createQuery(
            "select count(x) from Exemplaire x where x.livre.id = 12", Long.class).getSingleResult());
    assertEquals(2, nombre);
}
```

**Exercice 3** — Pour que personne ne crée un exemplaire sans l'ajouter à la liste de son livre : seul `Livre.ajouterExemplaire`, dans le même paquetage, l'appelle, et il remplit les deux côtés de la relation.

**Mini-projet 3** — La cascade essaie bien de supprimer les trois exemplaires de Germinal, mais des emprunts y font référence : Oracle refuse avec `ORA-02292` (un enregistrement fils existe), contrainte `EMPRUNT_EXEMPLAIRE_FK`. L'historique des emprunts protège le livre.

```java
// Chapitre 3, mini-projet
@Test
void ch03SupprimerUnLivreEmprunte() {
    RuntimeException e = assertThrows(RuntimeException.class,
            () -> emf().runInTransaction(em -> em.remove(em.find(Livre.class, 2L)))); // Germinal

    assertTrue(racine(e).getMessage().startsWith("ORA-02292"), racine(e).getMessage());
    assertTrue(racine(e).getMessage().contains("EMPRUNT_EXEMPLAIRE_FK"), racine(e).getMessage());
}
```

## Chapitre 4

**Exercice 1** — `@ManyToOne` : `EAGER` ; `@OneToMany` : `LAZY`. Le livre écrit `LAZY` partout pour ne jamais charger une relation sans l'avoir demandé, et choisir requête par requête (`join fetch`, graphe) ce qui doit l'être.

**Exercice 2** — Charger la liste pendant la transaction : une requête `select l from Livre l join fetch l.exemplaires where l.id = 2`, ou un simple appel à `exemplaires().size()` avant la fin de `callInTransaction`. Ou bien ne pas rendre l'entité : rendre directement, dans une liste ou un record, les codes-barres dont on a besoin (non exécuté).

**Mini-projet 4** — Douze requêtes sans `join fetch` : une pour les seize exemplaires, puis une par livre différent. Les exemplaires appartiennent à onze livres (le livre 11 n'en a pas, et plusieurs livres en ont deux ou trois) ; un livre déjà chargé reste dans le contexte. Avec `join fetch` : une seule requête, et les mêmes titres.

```java
// Chapitre 4, exercice 2
@Test
void ch04ExemplairesEtTitres() {
    List<String> nPlusUn = emf().callInTransaction(em -> em.createQuery(
            "select x from Exemplaire x order by x.id", Exemplaire.class)
            .getResultList().stream().map(x -> x.livre().titre()).toList());
    long requetesNPlusUn = nombreDe("select");

    JournalSql.vider();
    List<String> uneSeule = emf().callInTransaction(em -> em.createQuery(
            "select x from Exemplaire x join fetch x.livre order by x.id", Exemplaire.class)
            .getResultList().stream().map(x -> x.livre().titre()).toList());

    assertEquals(nPlusUn, uneSeule);
    assertEquals(16, uneSeule.size());
    assertEquals(12, requetesNPlusUn); // 1 + 11 livres différents
    assertEquals(1, nombreDe("select"));
}
```

## Chapitre 5

**Exercice 1** — La valeur voyage à part de la requête : une apostrophe (`N'Guessan`) ne casse rien, une valeur malveillante ne peut pas changer le sens de la requête (injection SQL), et la même requête préparée sert pour toutes les valeurs.

**Exercice 2**

```java
// Chapitre 5, exercice 2
@Test
void ch05GrandsEmprunteurs() {
    List<String> lignes = emf().callInTransaction(em -> em.createQuery("""
            select p.nom, count(e)
            from Emprunt e join e.membre m join m.personne p
            group by p.nom
            having count(e) >= 3
            order by count(e) desc, p.nom""", Object[].class)
            .getResultList().stream()
            .map(l -> l[0] + " = " + l[1])
            .toList());

    assertEquals(List.of("Awa Koné = 4", "Aminata Diallo = 3", "Jean Kouassi = 3", "Koffi Yao = 3"), lignes);
}
```

**Exercice 3** — `setFirstResult(10)` : on saute les pages 1 et 2 (2 × 5 livres). La page 3 ne contient que les livres 11 et 12, soit deux titres, puisque la bibliothèque a douze livres.

**Mini-projet 5** — La sous-requête suit `e.exemplaire.livre` ; trois livres n'ont jamais été empruntés :

```java
// Chapitre 5, mini-projet
@Test
void ch05LivresJamaisEmpruntes() {
    List<String> titres = emf().callInTransaction(em -> em.createQuery("""
            select l.titre from Livre l
            where not exists (select 1 from Emprunt e where e.exemplaire.livre = l)
            order by l.id""", String.class)
            .getResultList());

    assertEquals(List.of("La Peste", "Les Contes d'Amadou Koumba", "Les Fleurs du mal"), titres);
}
```

## Chapitre 6

**Exercice 1** — Deux bibliothécaires corrigent rarement la même fiche au même moment : on accepte le risque, et `@Version` le détecte s'il se réalise. La limite d'emprunts, elle, doit tenir **à coup sûr**, et le conflit se produit justement quand deux guichets servent le même membre : on verrouille.

**Exercice 2** — La transaction est annulée et les objets de son contexte ne sont plus fiables : on relit la donnée dans une nouvelle transaction, puis on prévient l'utilisateur (« la fiche a été modifiée entre-temps »), ou l'on réapplique sa modification sur la nouvelle version si elle ne contredit pas l'autre.

**Mini-projet 6** — Sans verrou, le second guichet ne voit pas l'emprunt non validé du premier : il compte **deux** emprunts en cours, comme le premier. Il choisit PPR-002, le seul exemplaire libre du Petit Prince. L'index unique ne l'empêche pas : il interdit deux emprunts en cours du **même exemplaire**, or les deux guichets prêtent des exemplaires différents. Après les deux validations, Awa a **quatre** emprunts en cours (non exécuté).

## Chapitre 7

**Exercice 1** — À dire à Hibernate que l'entité n'est jamais modifiée : il ne garde pas de copie pour détecter les changements et n'écrit jamais d'`UPDATE` sur la vue.

**Exercice 2** — (17 + 9 + 4) jours × 0,50 € = 15 € :

```java
// Chapitre 7, exercice 2
@Test
void ch07TotalDesPenalites() {
    BigDecimal total = emf().callInTransaction(em -> (BigDecimal) em.createNativeQuery("""
            SELECT SUM(penalite(jours_retard)) FROM emprunt_etat
            WHERE etat = 'EN_RETARD'""")
            .getSingleResult());

    assertEquals(0, new BigDecimal("15").compareTo(total)); // (17 + 9 + 4) × 0,50
}
```

**Exercice 3** — Le trigger et `ServiceReservation` appliquent la même règle. Si le trigger existait pendant les tests du chapitre 8, un retour mettrait à jour les réservations deux fois : une fois par le trigger, dans Oracle, et une fois par le service, en Java, qui ne voit pas ce que le trigger a fait.

**Mini-projet 7** — Dans le **trigger**, la règle s'applique quel que soit le programme qui modifie la base (application, script, autre service), et ne peut pas être oubliée ; mais elle est invisible depuis Java, plus difficile à tester, et oblige à `refresh`. En **Java**, la règle est visible, testée avec le reste du code et proche du modèle du tome UML ; mais un programme qui écrit directement en base l'ignore. Pour la bibliothèque, dont une seule application écrit les emprunts, Java est un choix raisonnable : on supprime alors le trigger, pour que la règle n'existe qu'à un seul endroit.

## Chapitre 8

**Exercice 1** — Pour que les tests soient reproductibles : avec `LocalDate.now()`, la date de retour prévue changerait chaque jour, et aucun résultat ne serait stable. En test, on passe une horloge figée ; en production, `Clock.systemDefaultZone()`.

**Exercice 2** — L'emprunt est `RENDU`, avec 0 jour de retard :

```java
// Chapitre 8, exercice 2
@Test
void ch08EmprunterPuisRendre() {
    long id = emf().callInTransaction(em -> new ServiceEmprunt(em, HORLOGE).emprunter(6L, 1L).id());
    emf().runInTransaction(em -> new ServiceEmprunt(em, HORLOGE).rendre(id));

    Emprunt emprunt = emf().callInTransaction(em -> em.find(Emprunt.class, id));
    assertEquals(EtatEmprunt.RENDU, emprunt.etat(AUJOURDHUI));
    assertEquals(0, emprunt.joursDeRetard(AUJOURDHUI));
}
```

**Mini-projet 8** — Dans `emprunter`, après le verrou sur le membre et avant le comptage : une requête `select count(e) from Emprunt e where e.membre = :membre and e.retour is null and e.finPrevue < :aujourdhui`, et une `EmpruntImpossibleException` si le résultat n'est pas nul. Tests : un membre en retard refusé, un membre à jour accepté. Dans les données, Aminata Diallo (emprunt 7), Awa Koné (emprunt 8) et Fatou Traoré (emprunt 9) seraient refusées (non exécuté).

# Aide-mémoire : annotations, EntityManager et JPQL {.annexe .b}

## Annotations

| Annotation | Rôle | Chapitre |
|---|---|---|
| `@Entity`, `@Table(name)` | classe persistante, table | 1 |
| `@Id`, `@GeneratedValue(strategy = IDENTITY)` | clé primaire, fournie par la base | 1 |
| `@Column(name, nullable, unique, length)` | colonne ; les contraintes ne servent qu'à la création du schéma | 1 |
| `@Transient` | attribut non persistant | 1 |
| `@Enumerated(EnumType.STRING)` | énumération rangée par son nom | 1 |
| `@Converter(autoApply = true)` + `AttributeConverter` | type Java ↔ type de colonne | 1 |
| `@ManyToOne(fetch = LAZY)` + `@JoinColumn(name)` | clé étrangère (côté propriétaire) | 3 |
| `@OneToMany(mappedBy, cascade, orphanRemoval)` | liste inverse ; composition | 3 |
| `@OneToOne(fetch = LAZY)` | rôle 0..1 | 3 |
| `@OrderBy("attribut")` | ordre d'une liste | 3 |
| `@Version` | verrouillage optimiste | 6 |
| `@Immutable` (Hibernate) | entité en lecture seule (vue) | 7 |

## EntityManager et EntityManagerFactory

| Appel | Effet |
|---|---|
| `Persistence.createEntityManagerFactory("unité")` | une fabrique par application |
| `emf.runInTransaction(em -> …)`, `callInTransaction` | une transaction, validée ou annulée (JPA 3.2) |
| `em.find(Classe, clé)`, `find(…, LockModeType)` | lire par la clé, éventuellement en verrouillant ; `null` si absente |
| `em.persist(objet)` | rendre géré ; `INSERT` (immédiat avec `IDENTITY`) |
| `em.merge(detache)` | recopier dans l'objet géré, et rendre ce dernier |
| `em.remove(gere)` | `DELETE` au flush |
| `em.flush()` | envoyer les modifications, sans valider |
| `em.detach(o)`, `em.clear()` | oublier un objet, tous les objets |
| `em.refresh(o)` | relire la ligne en base |
| `em.contains(o)` | l'objet est-il géré ? |

## JPQL

| Besoin | Écriture |
|---|---|
| paramètre | `where l.auteur = :auteur` + `setParameter("auteur", …)` |
| jointure | `from Emprunt e join e.membre m` |
| charger une relation | `join fetch e.membre` |
| projection | `select new paquetage.Record(e.a, e.b) …` |
| sous-requête | `where not exists (select 1 from Emprunt e where …)` |
| regrouper | `group by l.genre having count(e) >= 3` |
| page | `setFirstResult(n)`, `setMaxResults(taille)` |
| un résultat, plusieurs | `getSingleResult()`, `getResultList()` |
| SQL d'Oracle | `em.createNativeQuery("SELECT …")` |
| procédure | `em.createStoredProcedureQuery("nom")` |

## Exceptions rencontrées

| Exception | Cause |
|---|---|
| exception de validation du schéma au démarrage | `validate` : une entité et sa table ne correspondent pas |
| `PersistenceException` (cause `ORA-…`) | une contrainte de la base a refusé l'écriture |
| `LazyInitializationException` (Hibernate) | relation non chargée, contexte fermé |
| `RollbackException`, cause `OptimisticLockException` | la version a changé depuis la lecture |
| `LockTimeoutException` | verrou pessimiste non obtenu dans le délai (`ORA-00054`) |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et tout le code a été écrit et exécuté pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 8 | Nisha Parameswaran Kurur, *Mastering Java Persistence API (JPA)*, BPB Publications, 2022 — progression du cours : entités, cycle de vie, relations, chargement, JPQL et Criteria, verrouillage. |
| 0 à 8 | *Jakarta Persistence 3.2*, spécification, Eclipse Foundation — https://jakarta.ee/specifications/persistence/3.2/ |
| 0 à 8 | *Hibernate ORM 7.1 User Guide* — https://docs.hibernate.org/orm/7.1/userguide/html_single/ |
| 0, 7, 8 | Les tomes précédents de la série : *SQL et Oracle* (schéma, données, vue, PL/SQL), *UML et modélisation* (modèle de référence, règles d'emprunt), *Apprendre Quarkus* (Hibernate ORM dans Quarkus). |
