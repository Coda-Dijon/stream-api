# Kata Stream API — Les flux de l'Upside Down

> Chapitre bonus du [calendrier de l'Avent Coda 2026](https://coda-school.github.io/advent-2026/)

## Contexte
Depuis l'apparition de l'`Upside Down`, les lutins du Pôle Nord ont appris une leçon à leurs dépens (chapitre 11) :

> Tout ce qui garde une mémoire peut être influencé.
> Plus un programme est complexe, implicite, mutable… plus le Mind Flayer y trouve prise.

Les boucles `for` qui modifient des compteurs, des listes temporaires et des variables d'état sont devenues des portes d'entrée pour le `Mind Flayer`.
Le Père Noël a donc donné un ordre clair : toutes les données de l'atelier (registre des enfants, productions des lutins, relevés des capteurs, hotte, mémoire de l'Upside Down...) seront désormais analysées **de façon déclarative**, avec la **Stream API** de Java.

Pas de boucle.
Pas d'état partagé.
Juste des **flux** : une source, des transformations, un résultat.

## Le principe
Tous les tests sont déjà écrits et **ils échouent tous** : c'est normal.
Chaque test contient une valeur bidon (`List.of()`, `0`, `null`, `Map.of()`...) ou une méthode qui lève `UnsupportedOperationException("À implémenter")`.

Ton travail : remplacer ces valeurs par une **vraie requête sur un flux**, jusqu'à ce que le test passe... pour la bonne raison.

Les règles :
- ❌ aucune boucle `for` / `while`
- ❌ ne modifie ni les assertions ni les jeux de données (`school.coda.stream.data`)
- ✅ réponds aux questions `❓` (prédictions) et corrige les bugs `🐞`
- ✅ lis bien l'intitulé de chaque test (`@DisplayName`) : il contient parfois une contrainte (« en un seul passage », « sans boxing »...)
- ✅ bloqué·e ? La Javadoc de chaque classe de test liste les notions du module, et la [Javadoc de `java.util.stream`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/package-summary.html) est ton amie
- ✅ une fois au vert, relis ton code : est-il lisible ? peut-on le simplifier ?

## Prérequis et commandes
- **Java 25** (les Gatherers du module 7 sont finalisés depuis Java 24)
- Maven 3.9+
- [Vavr](https://vavr.io) 1.1 (module 09, téléchargé par Maven)

```bash
mvn test                                    # tous les modules
mvn test -Dtest='FonctionsTest'             # un seul module
mvn test -Dtest='CollectorsTest#top3*'      # un seul test
```

## Les modules
Les modules sont progressifs : fais-les dans l'ordre.

Le module 09 est une session de prise en main de [Vavr](https://vavr.io), une bibliothèque fonctionnelle qui va plus loin que la Stream API : collections immuables, et types pour modéliser l'absence et l'échec sans exception ni `null`.

| #  | Module                                                                                  | Concepts                                                                                                                                                                | Clins d'œil au calendrier                          |
|----|-----------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------|
| 00 | [Fonctions](src/test/java/school/coda/stream/m00_fonctions)                             | lambdas, `Function`, `Predicate`, `BiFunction`, références de méthode, `andThen` / `compose`, `and` / `negate`, `Optional`                                              | message binaire (ch. 1), registre (ch. 2)          |
| 01 | [Création](src/test/java/school/coda/stream/m01_creation)                               | `Stream.of`, `Arrays.stream`, `IntStream.rangeClosed`, `Stream.iterate`, `Stream.generate`, `chars()`, `splitAsStream`, `Files.lines`, `ofNullable`, `concat`, paresse | clochettes (ch. 4), GQS (ch. 6), portails (ch. 10) |
| 02 | [Opérations intermédiaires](src/test/java/school/coda/stream/m02_operations_intermediaires) | `filter`, `map`, `distinct`, `sorted`, `Comparator.comparing` / `thenComparing` / `reversed`, `skip`, `limit`, `takeWhile`, `dropWhile`                               | températures (ch. 8)                               |
| 03 | [Opérations terminales](src/test/java/school/coda/stream/m03_operations_terminales)     | `count`, `anyMatch` / `allMatch` / `noneMatch`, `findFirst`, `min` / `max`, `sum`, `average`, `summaryStatistics`, `reduce`, `toList()`                                 | GQS (ch. 6)                                        |
| 04 | [flatMap](src/test/java/school/coda/stream/m04_flatmap)                                 | `flatMap`, `flatMapToInt`, `mapMulti`, `Optional::stream`                                                                                                               | liste de fabrication des jouets                    |
| 05 | [Collectors](src/test/java/school/coda/stream/m05_collectors)                           | `joining`, `toMap`, `groupingBy` (+ `counting`, `mapping`, `summingInt`, `averagingInt`, `maxBy`, `filtering`, `flatMapping`, `collectingAndThen`), `partitioningBy`, `teeing`, `summarizingInt` | top 3 par atelier (ch. 5), morse (ch. 16) |
| 06 | [Avancés](src/test/java/school/coda/stream/m06_avances)                                 | indices avec `IntStream.range`, `Collector.of`, ordre d'évaluation, `parallel()` et ses pièges, `List.reversed()`                                                       | le sac du Père Noël                                |
| 07 | [Gatherers](src/test/java/school/coda/stream/m07_gatherers)                             | `windowFixed`, `windowSliding`, `scan`, `fold`, `mapConcurrent`, `Gatherer.ofSequential` (intégrateur, finisseur)                                                       | détecteur de portails (ch. 9 et 10)                |
| 08 | [Mémoire de l'Upside Down](src/test/java/school/coda/stream/m08_upside_down)            | récursion + flux sur un arbre de 533 objets chargé depuis un JSON, regroupements, recherche de chemin                                                                   | la mémoire et la faille (ch. 22 et 23)             |
| 09 | [Vavr](src/test/java/school/coda/stream/m09_vavr)                                      | collections immuables et persistantes (`List`, `Map`, `CharSeq`, `Tuple`), `sliding`, `foldLeft`, `scanLeft`, `partition` ; `Option`, `Try`, `Either`, `Validation` ; `Function1.memoized` | sans exceptions (ch. 18), GQS corrompus (ch. 6) |

## Les données
Tout se trouve dans [`school.coda.stream.data`](src/test/java/school/coda/stream/data) :
- `PoleNord.LUTINS` : 12 lutins (Tiko, Luma, Brum...), leur atelier, leur ancienneté et leurs productions
- `PoleNord.REGISTRE` : 15 enfants, leur sagesse et leurs souhaits ; `estSage()` décide entre cadeau et charbon
- `PoleNord.HOTTE` : les cadeaux prêts à charger dans le traîneau
- `PoleNord.RELEVES` : les relevés des capteurs thermiques de 5 zones ; `EtatZone.depuis(...)` applique les règles du chapitre 9
- `Signaux` : le morse de l'Upside Down et la table des symboles GQS
- `src/test/resources/portails.log` : le journal des détecteurs de portails
- `src/test/resources/memoire-upside-down.json` : un fragment de la mémoire de l'Upside Down, généré par [`tools/generate_memory.py`](tools/generate_memory.py) (déterministe)

## Antisèche
Un flux se lit comme une phrase : **une source**, **0..n opérations intermédiaires**, **une opération terminale**.

```java
REGISTRE.stream()                          // source
    .filter(Enfant::estSage)               // intermédiaire (sans état)
    .sorted(comparing(Enfant::sagesse))    // intermédiaire (avec état)
    .map(Enfant::prenom)                   // intermédiaire (sans état)
    .toList();                             // terminale : c'est elle qui déclenche tout le calcul
```

| Famille                       | Opérations                                                                                     |
|-------------------------------|------------------------------------------------------------------------------------------------|
| Intermédiaires sans état      | `filter`, `map`, `mapToInt`, `flatMap`, `mapMulti`, `peek`                                     |
| Intermédiaires avec état      | `distinct`, `sorted`, `gather` (selon le gatherer)                                             |
| Intermédiaires court-circuit  | `limit`, `takeWhile`                                                                           |
| Terminales                    | `toList`, `collect`, `forEach`, `reduce`, `count`, `min`, `max`, `sum`, `average`              |
| Terminales court-circuit      | `findFirst`, `findAny`, `anyMatch`, `allMatch`, `noneMatch`                                    |

À retenir :
- un flux est **paresseux** : sans opération terminale, rien ne s'exécute
- un flux est **à usage unique** : une fois consommé, il faut en recréer un
- un flux ne modifie **jamais** sa source
- `Stream.toList()` renvoie une liste **non modifiable**, `collect(Collectors.toList())` ne garantit rien
- en parallèle, évite tout **effet de bord** et utilise une **identité neutre** dans `reduce`

## Pour aller plus loin
- **Performance (module 8)** : combien de fois parcours-tu l'arbre complet ? Avec les millions d'objets du chapitre 23, faudrait-il aplatir la mémoire une seule fois et garder le résultat ?
- **Parallèle** : mesure le temps d'un même calcul avec et sans `parallel()` sur 10 éléments, puis sur 10 millions. Quand est-ce rentable ?
- **Gatherers** : écris ton propre `windowSliding` avec `Gatherer.ofSequential`.
- Compare tes solutions avec celles de tes camarades : il existe souvent plusieurs requêtes correctes, laquelle est la plus lisible ?

## Solutions
La branche `solution` (`git switch solution`) contient une proposition de solution pour chaque exercice.
Les commentaires `📝` qu'elle contient expliquent les pièges à retenir : de quoi alimenter le débrief.
Essaie vraiment avant d'aller la consulter 😉

## Ressources
- [Javadoc `java.util.stream`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/package-summary.html)
- [JEP 485 : Stream Gatherers](https://openjdk.org/jeps/485)
- [Documentation de Vavr](https://docs.vavr.io)
- [Javadoc `Collectors`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/Collectors.html)
