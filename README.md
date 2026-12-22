# TP Java : « Catch me if you can ! » — Globe 3D des vols (TP3D)

Projet Java réalisé dans le cadre des TP de Java de l'ENSEA.
Auteurs : NAITMAZI, BUFFARD

## Objectif

Afficher une **Terre en 3D qui tourne** (JavaFX). Quand on fait un **clic droit** sur le globe :

1. le programme retrouve l'**aéroport le plus proche** du point cliqué (fichier CSV) et le marque par une **boule rouge** ;
2. il interroge l'API **aviationstack** pour obtenir les vols qui **arrivent** à cet aéroport ;
3. il marque par des **boules jaunes** les aéroports d'où partent ces vols.

## Avancement

Tout le sujet est réalisé, jusqu'à la section 7 (requête dans un processus séparé).

| Partie du sujet | Contenu | Classes | État |
|---|---|---|---|
| 3. Aéroports | Lecture du CSV, recherche par code, aéroport le plus proche, distance | `Aeroport`, `World` | Terminée |
| 4. Travail à la maison | Installation de JavaFX, premier programme | `Interface` | Terminée |
| 5. Interface | Globe texturé, caméra, zoom, rotation, clic droit, boules rouge et jaune | `Interface`, `Earth` | Terminée |
| 6. Vols et JSON | Classe `Flight`, lecture du JSON, appel de l'API | `Flight`, `JsonFlightFillerOracle` | Terminée |
| 7. Un petit dernier pour la route | Requête réseau dans un processus séparé (`Runnable`) | `Interface` | Terminée |

## Aperçu

![Globe avec les boules rouges et jaunes](images/globe_test.png)

*Capture réelle du programme en mode `LIVE = false` : les **boules rouges** sont les aéroports sur lesquels nous avons fait un clic droit, les **boules jaunes** sont les aéroports de départ des vols lus dans `test.txt` (une réponse de l'API aviationstack enregistrée). En mode `LIVE = true`, la même chaîne s'exécute avec les vols en direct de l'aéroport cliqué.*

![Programme en cours d'exécution dans IntelliJ](images/interface_console.png)

*Capture réelle pendant l'exécution (mode `LIVE = false`). Dans la console, chaque clic droit affiche la latitude et la longitude du clic, l'aéroport le plus proche (Faro, Springfield, Billings) et le nombre de vols lus. Il est toujours de 100 car `test.txt` est relu à chaque fois. La Terre continue de tourner pendant ce temps.*

## Lancer le programme

Prérequis : JDK 11 ou plus (développé avec OpenJDK 25) et IntelliJ IDEA.

### Tests en console

Lancer la classe `Main` (triangle vert dans la marge du code).

### Interface JavaFX

1. Télécharger le SDK JavaFX (Windows, x64, SDK) sur https://gluonhq.com/products/javafx/ et le dézipper (développé avec la version 27.0.1).
2. Dans IntelliJ : *File > Project Structure > Libraries > + > Java*, puis choisir le dossier `lib` du SDK. Faire de même avec les deux jars `javax.json` du dossier `lib/` du projet.
3. Créer une configuration d'exécution pour la classe `TP3D.Interface` et ajouter dans *VM options* (en adaptant le chemin) :

```
--module-path "C:\chemin\vers\javafx-sdk\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics
```

Le dernier paramètre est facultatif : il supprime les avertissements de Java sur l'accès au code natif.

4. Lancer **cette configuration** (et non « Current File » ni le triangle de la marge), sinon IntelliJ affiche « JavaFX runtime components are missing ».

### Utiliser la vraie API (facultatif)

1. Créer un compte gratuit sur https://aviationstack.com et copier la clé.
2. Créer à la racine du projet un fichier `apikey.txt` qui contient uniquement la clé.
3. Dans `Interface.java`, mettre `LIVE = true`.

Sans cette étape, le programme fonctionne avec `LIVE = false` et le fichier `test.txt`.

## Utilisation

- **Glisser avec le bouton gauche enfoncé** : zoom (vers le haut, on s'approche de la Terre ; vers le bas, on s'en éloigne).
- **Molette** : le même zoom, en plus.
- **Clic gauche** : affiche les coordonnées du clic dans la console.
- **Clic droit sur la Terre** : latitude et longitude et aéroport le plus proche dans la console, boule rouge sur cet aéroport, puis boules jaunes sur les aéroports de départ des vols qui y arrivent.

## Structure du projet

```
TP_JAVA_NAITMAZI_BUFFARD
├── src
│   ├── Main.java                      tests en console
│   └── TP3D
│       ├── Aeroport.java              un aéroport
│       ├── World.java                 liste des aéroports + recherches
│       ├── Earth.java                 le globe 3D et les boules
│       ├── Interface.java             fenêtre JavaFX, souris, appel de l'API
│       ├── Flight.java                un vol
│       └── JsonFlightFillerOracle.java   JSON -> liste de vols
├── lib
│   ├── javax.json-api-1.1.jar         bibliothèque JSON (interfaces)
│   └── javax.json-1.1.jar             bibliothèque JSON (implémentation)
├── images
│   ├── uml_sujet.png                  diagramme UML de l'énoncé
│   ├── diagramme_uml.png              diagramme UML de notre code
│   ├── diagramme_thread.png           schéma du thread (clic droit)
│   ├── diagramme_json.png             schéma du format de la réponse de l'API
│   ├── globe_test.png                 capture du globe (mode test.txt)
│   ├── interface_console.png          capture du programme et de la console (mode test.txt)
│   ├── live_amerique_du_sud.png       capture en mode LIVE = true
│   └── live_afrique.png               capture en mode LIVE = true
├── airport-codes_no_comma.csv         liste des aéroports
├── Earth.png                          texture de la Terre (fournie sur Moodle)
├── test.txt                           réponse de l'API enregistrée (100 vols)
├── apikey.txt                         clé API (NON versionnée, voir .gitignore)
├── .gitignore
└── README.md
```

Le CSV, `Earth.png` et `test.txt` sont à la **racine du projet** : les chemins du code sont relatifs à cette racine.

## Comment ça marche, en un coup d'œil

```mermaid
flowchart TD
    A["Clic droit sur le globe"] --> B["Coordonnées de texture (u, v)<br/>PickResult.getIntersectedTexCoord"]
    B --> C["Latitude et longitude<br/>lat = 180 x (0,5 - v), lon = 360 x (u - 0,5)"]
    C --> D["World.findNearestAirport<br/>aéroport le plus proche"]
    D --> E["Earth.displayRedSphere<br/>boule rouge"]
    D --> F["Nouveau thread : requête aviationstack<br/>(ou lecture de test.txt)"]
    F --> G["JsonFlightFillerOracle<br/>liste de Flight"]
    G --> H["Platform.runLater<br/>retour dans le fil JavaFX"]
    H --> I["Earth.displayYellowSphere<br/>boules jaunes (départs)"]
```

## Diagrammes de classes

**Diagramme de l'énoncé** (Figure 1 du sujet) :

![Diagramme de classes de l'énoncé](images/uml_sujet.png)

**Diagramme de notre implémentation** :

![Diagramme de classes de notre implémentation](images/diagramme_uml.png)

Notre diagramme reprend les six classes de l'énoncé et leurs relations (`Earth` hérite de `Group`, `Interface` hérite de `Application`, un `Flight` référence deux `Aeroport`). On y trouve en plus quelques attributs et méthodes liés à l'affichage, à la requête réseau et au thread, par exemple `requestCount`, `fetchFlights`, `displayDepartures` et la classe interne `FlightRequest` (le `Runnable`).

Le texte du sujet écrit parfois `JsonFlightFiller` et `displayYellowBall`, alors que son diagramme donne `JsonFlightFillerOracle` et `displayYellowSphere` : nous avons suivi le diagramme.

## Les étapes en détail

### 1. Les aéroports : `Aeroport` et `World` (section 3)

**`Aeroport`** modélise un aéroport : code IATA, nom, pays, latitude, longitude.

- `toString()` est surchargée : `Paris-Orly Airport (ORY), FR [48.7233333, 2.3794444]`.
- `calculDistance(Aeroport a)` renvoie la distance en km entre deux aéroports.

**`World`** lit le fichier CSV et garde la liste des aéroports.

- Seuls les aéroports de type **`large_airport`** sont conservés, comme demandé : **616 aéroports**.
- `findByCode(String code)` : recherche par code IATA exact, renvoie `null` si l'aéroport n'existe pas.
- `findNearestAirport(double longitude, double latitude)` : parcourt la liste et renvoie l'aéroport dont la distance au point est minimale (longitude en premier, comme dans le fichier).
- `distance(lon1, lat1, lon2, lat2)` (méthode privée) : distance en km entre deux points GPS.
- `main` : le test du listing 3 du sujet (résultat ci-dessous).

**Lecture du CSV.** Les noms et les coordonnées contiennent des virgules à l'intérieur de guillemets, donc un simple `split(",")` casserait les lignes. On coupe uniquement sur les virgules situées **hors des guillemets**, avec l'expression régulière :

```java
line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)")
```

Colonnes utilisées : 1 = type, 2 = nom, 5 = pays, 9 = code IATA, 11 = `"longitude, latitude"` (la **longitude vient en premier**).

**Calcul de la distance.** On utilise la norme donnée dans l'énoncé, avec Θ la latitude et Φ la longitude :

```
norme = (Θ2 - Θ1)² + ((Φ2 - Φ1) · cos((Θ2 + Θ1) / 2))²
```

Les écarts sont convertis en radians, puis `distance = 6371 × √norme` (rayon de la Terre en km). Le facteur `cos(latitude moyenne)` corrige le fait que les méridiens se rapprochent quand on monte vers les pôles.

**Test.** Le `main` de `World` (listing 3 du sujet) cherche l'aéroport le plus proche du point de latitude 48.866 et de longitude 2.316 (Paris) et le code `CDG`. On obtient :

```
Found 616 airports.
Paris-Orly Airport (ORY), FR [48.7233333, 2.3794444]
16,5 km
Charles de Gaulle International Airport (CDG), FR [49.012798, 2.55]
23,6 km
```

L'aéroport le plus proche est bien Orly.

**Points d'attention sur le CSV.**

- Certaines lignes ont une virgule non protégée dans le nom, ce qui décale les colonnes (c'est ce qui provoquait une `NumberFormatException` sur la ligne « 03OI »). Aucune ne concerne un `large_airport` : le filtre sur le type les écarte.
- Dix grands aéroports n'ont pas de code IATA : ils sont dans la liste mais ne peuvent pas être trouvés par `findByCode`.

### 2. Mise en place de JavaFX (section 4)

JavaFX n'est pas inclus dans le JDK. Nous avons installé le SDK JavaFX et configuré IntelliJ : voir « Lancer le programme » plus bas.

### 3. Le globe : `Earth` et `Interface` (section 5)

**`Earth`** (étend `Group`) :

- une `Sphere` de rayon **300** pixels, avec la texture `Earth.png` appliquée par un `PhongMaterial` (`setDiffuseMap`, puis `setMaterial`) ;
- une **rotation** autour de l'axe Y : un objet `Rotate` ajouté aux transformations du groupe, dont l'angle est mis à jour par un `AnimationTimer`. Un tour dure **15 secondes** (`SECONDS_PER_TURN`) : `angle = -t × 360 / (15 × 10⁹)`, avec `t` le temps en nanosecondes. Le signe moins inverse le sens de rotation pour que la Terre tourne dans le sens réel.

**`Interface`** (étend `Application`) :

- une fenêtre contenant un `Earth` à la place du `Group` de base ;
- une **caméra** `PerspectiveCamera` reculée de 1000 pixels (`setTranslateZ(-1000)`, comme dans le sujet), `NearClip` 0.1, `FarClip` 2000, champ de vision 35° ;
- un **zoom** : quand on glisse la souris avec le bouton gauche enfoncé, on modifie la translation Z de la caméra avec `tz.setZ(...)`, une transformation `Translate` ajoutée aux transformations de la caméra (`camera.getTransforms().add(tz)`). La caméra reste ainsi entre -1800 et -400, pour ne pas traverser la Terre ni la perdre de vue. La molette de la souris fait le même zoom ;
- `listOfFlight`, la liste des vols de la dernière requête ;
- un **clic gauche** qui affiche les coordonnées du clic dans la console.

Sans caméra, la sphère serait centrée sur le point (0, 0), c'est-à-dire le coin supérieur gauche de la fenêtre : on n'en verrait qu'un quart. La caméra recule la vue et la centre sur l'origine.

### 4. Du clic à l'aéroport le plus proche (section 5)

Au clic droit, le gestionnaire de souris récupère le `PickResult` de l'événement. Sa méthode `getIntersectedTexCoord()` donne le point cliqué **dans l'image de la texture**, sous la forme de deux nombres entre 0 et 1 :

- `u` (horizontal) : 0 = longitude -180°, 1 = longitude +180° ;
- `v` (vertical) : 0 = pôle Nord, 1 = pôle Sud.

D'où la conversion :

```java
double latitude  = 180 * (0.5 - uv.getY());
double longitude = 360 * (uv.getX() - 0.5);
```

On appelle alors `findNearestAirport(longitude, latitude)` (longitude en premier).

Deux détails importants :

- `getIntersectedTexCoord()` renvoie `null` si le clic est à côté du globe : le code le vérifie ;
- le `Pane` qui contient le globe capturait les clics à la place de la sphère. Il faut appeler `pane.setPickOnBounds(false)` pour que le clic atteigne la sphère.

### 5. Les boules rouges et jaunes (section 5)

`Earth.createSphere(Aeroport, Color)` fabrique une petite sphère de rayon 2 placée sur l'aéroport. Elle est ajoutée au **groupe `Earth`** : elle tourne donc avec la Terre.

Placement, avec `θ` la latitude corrigée, `φ` la longitude en radians et `R = 300` :

```
X =  R · cos θ · sin φ
Y = -R · sin θ
Z = -R · cos θ · cos φ
```

(l'axe Y de JavaFX pointe vers le bas, d'où le signe moins).

**Correction de latitude.** Dans un premier temps, nous avions pris `θ` = la latitude en radians, et les boules tombaient à côté des aéroports. Nous avons mesuré l'écart avec un `Point3D` : un point de latitude 18,44° dans l'image se retrouvait à 11,8° sur la sphère. L'explication est que la texture d'une `Sphere` JavaFX est étalée **linéairement en hauteur** (donc en `sin θ`), alors que l'image `Earth.png` est linéaire en latitude. La bonne formule est donc :

```java
double theta = Math.asin(latitude / 90.0);
```

Avec cette correction, les boules tombent exactement sur les aéroports (vérifié à l'écran sur plusieurs aéroports).

Les méthodes de `Earth` :

- `displayRedSphere(Aeroport)` : boule rouge sur l'aéroport d'arrivée ;
- `displayYellowSphere(Aeroport)` : boule jaune sur un aéroport de départ ; les boules jaunes sont mémorisées dans une liste ;
- `clearYellowSpheres()` : efface les boules jaunes, avant d'afficher celles d'un nouvel aéroport ;
- `getEarth()` : renvoie la sphère `sph` qui représente la Terre. `Interface` l'utilise pour ne traiter que les clics droits faits sur la Terre elle-même, et non sur une petite boule.

### 6. Les vols : `Flight` et le JSON (section 6)

**`Flight`** : code et nom de la compagnie, numéro de vol, aéroport et heure de départ, aéroport et heure d'arrivée (`LocalDateTime`). Les aéroports sont des objets `Aeroport` de `World`. Sa méthode `toString()` donne par exemple `AF1234 (Air France) : CDG 2026-12-02T08:00 -> JFK 2026-12-02T15:10` (un `?` remplace un aéroport inconnu).

**`JsonFlightFillerOracle`** transforme la réponse JSON de l'API en liste de `Flight`. Elle utilise la bibliothèque `javax.json` (jars dans `lib/`, ajoutés comme bibliothèque du projet).

- Le constructeur reçoit le texte JSON et le `World`. Il lit le tableau `data`, puis, pour chaque vol, les objets `departure`, `arrival`, `airline` et `flight`.
- Les aéroports sont retrouvés **par leur code IATA** avec `World.findByCode`.
- Les dates (`2026-12-02T15:15:00+00:00`) sont lues avec `OffsetDateTime.parse(...).toLocalDateTime()`.
- `getList()` renvoie la liste, `displayFlight()` l'affiche dans la console.
- Son `main` lit `test.txt` et affiche les vols : c'est le test du listing 10 du sujet.

**Lecture tolérante.** Avec de vraies données, l'API renvoie souvent `null` (par exemple un numéro de vol absent). Un simple `getString` plante alors avec une `ClassCastException`. Nous avons donc écrit trois petites méthodes d'aide (`object`, `text`, `dateTime`) qui renvoient `null` quand le champ est absent, et chaque vol est lu dans un `try/catch` : un vol mal formé n'empêche pas de lire les autres. Un numéro de vol manquant devient 0. Le fichier `test.txt` donne bien ses **100 vols**.

Un vol dont l'aéroport de départ n'est pas un `large_airport` a un départ `null` : il est conservé dans la liste, mais aucune boule n'est dessinée pour lui.

### 7. L'API aviationstack (section 6)

Requête utilisée (le plan gratuit n'accepte que `http`) :

```
http://api.aviationstack.com/v1/flights?access_key=CLE&arr_iata=CODE_IATA
```

Elle renvoie les vols à destination de `CODE_IATA`, par pages de **100 résultats** (nous exploitons la première page). Le code utilise `HttpClient`, `HttpRequest` et `HttpResponse` du package `java.net.http` (JDK 11 ou plus).

**Format de la réponse.** L'API renvoie un objet JSON. Les vols sont dans le tableau `data` ; chaque vol contient notamment les objets `departure`, `arrival`, `airline` et `flight`. En cas d'échec (quota atteint, clé invalide), il n'y a pas de `data` mais un objet `error` avec un `code` et un `message`.

![Schéma du format de la réponse de l'API](images/diagramme_json.png)

*Schéma simplifié : les champs marqués d'une étoile (`*`), dans les cadres verts, sont ceux que lit notre `JsonFlightFillerOracle`. Les autres champs de l'API ne sont pas tous représentés.*

- **La clé API est secrète** : elle est lue dans le fichier `apikey.txt`, listé dans `.gitignore`. Elle n'est donc jamais publiée sur GitHub.
- **Mode test** : dans `Interface`, la constante `LIVE` choisit la source des vols.
  - `LIVE = false` (valeur par défaut) : le programme lit `test.txt`, une réponse enregistrée. C'est instantané et ça ne consomme pas le quota gratuit de l'API. Dans ce mode, tous les aéroports renvoient les mêmes 100 vols.
  - `LIVE = true` : le programme interroge réellement l'API (1 requête par clic droit) et récupère les vols **en direct à destination de l'aéroport cliqué**. Le nombre de vols et les boules jaunes changent donc d'un aéroport à l'autre. Résultats observés : par exemple 57 vols vers LXR (Louxor), 23 vols vers FTW (Fort Worth), 62 vols vers VVI (Viru Viru) et 22 vols vers KRT (Khartoum, voir les captures de la section « Comparaison »).
  - **Quota.** Le plan gratuit d'aviationstack est limité à 100 requêtes par mois et par clé : chaque clic droit en mode `LIVE = true` en consomme une. En testant, nous avons atteint cette limite : l'API répond alors `usage_limit_reached` au lieu de la liste de vols. Le programme ne plante pas : il affiche le message d'erreur de l'API dans la console, et aucune boule jaune n'est dessinée. Les captures du mode direct ont été faites avec des requêtes encore disponibles. Par défaut, le programme reste en `LIVE = false`, pour ne pas consommer le quota.

### 8. La requête dans un processus séparé (section 7)

Au début, `client.send(...)` **attendait** la réponse du réseau dans le fil principal de JavaFX (le *JavaFX Application Thread*), le même qui dessine et fait tourner la Terre. L'animation se figeait donc le temps de la requête.

Solution, dans `Interface.displayDepartures` :

- la partie lente (requête et lecture du JSON) est mise dans une classe **`FlightRequest`** qui implémente **`Runnable`** (sa méthode `run()` fait le travail), exécutée par un **`Thread`** à part (en mode *daemon*, pour ne pas bloquer la fermeture du programme) ;
- JavaFX interdit de modifier l'affichage depuis un autre fil : l'ajout des boules jaunes est donc renvoyé au fil JavaFX avec **`Platform.runLater(...)`** ;
- un compteur `requestCount` numérote les requêtes. Si l'on fait deux clics droits rapprochés, la réponse la plus ancienne, arrivée en retard, est **ignorée** : sans cela, les boules d'un ancien aéroport s'afficheraient par-dessus les nouvelles. Ce compteur n'est modifié et lu que dans le fil JavaFX, il n'y a donc pas de conflit entre fils.

![Déroulement d'un clic droit avec le thread secondaire](images/diagramme_thread.png)

*Ce que fait chaque fil pendant un clic droit : le fil JavaFX n'attend jamais la réponse de l'API.*

Résultat : la Terre continue de tourner pendant l'appel à l'API, et les boules jaunes apparaissent d'un coup à l'arrivée de la réponse. Une boule jaune n'est dessinée qu'une fois par aéroport de départ (un `HashSet` de codes IATA évite les doublons).

## Comparaison : `LIVE = false` et `LIVE = true`

| | `LIVE = false` | `LIVE = true` |
|---|---|---|
| Source des vols | `test.txt` (réponse enregistrée de l'API) | API aviationstack, en direct |
| Nombre de vols dans la console | Toujours 100 (le même fichier est relu) | Dépend de l'aéroport cliqué (100 au maximum : c'est la taille d'une page de résultats) |
| Boules jaunes | Toujours les mêmes | Différentes pour chaque aéroport cliqué |
| Clé API (`apikey.txt`) | Inutile | Nécessaire |
| Quota | Aucun | 1 requête par clic droit |

**Captures en mode `LIVE = true`** (la ligne `private static final boolean LIVE = true;` est visible dans le code) :

![Mode LIVE = true, clics en Amérique du Sud](images/live_amerique_du_sud.png)

*Clics en Amérique du Sud : la console affiche 100 vols vers MAO (Manaus) et BEL (Belém), mais seulement **62 vols vers VVI** (Viru Viru, Bolivie). Les boules jaunes dessinées sont celles des départs de ces vols.*

![Mode LIVE = true, clics en Afrique et en Asie](images/live_afrique.png)

*Clics en Afrique, en Asie et aux États-Unis : 100 vols vers LIT (Little Rock) et XIY (Xi'an), mais seulement **22 vols vers KRT** (Khartoum). En mode `LIVE = false`, Khartoum afficherait aussi 100 vols, car le même fichier est relu : c'est la différence entre les deux modes.*

## Difficultés rencontrées

| Problème | Cause | Solution |
|---|---|---|
| `NumberFormatException` pendant la lecture du CSV | Virgule non protégée dans le nom de certains aéroports | Découpage hors guillemets, puis filtre sur `large_airport` |
| `FileNotFoundException` sur le CSV | Mauvais chemin du fichier | CSV placé à la racine du projet |
| « Module javafx.controls not found » | Mauvais chemin du SDK dans les VM options | Chemin corrigé, options mises dans *VM options* |
| Le clic droit ne trouvait pas le globe | Le `Pane` captait le clic (coordonnée de texture `null`) | `pane.setPickOnBounds(false)` |
| Boules rouges à côté des aéroports | La texture est linéaire en `sin(latitude)` | `θ = asin(latitude / 90)` |
| `ClassCastException` sur les vraies données | Champs `null` dans le JSON (numéro de vol…) | Lecture tolérante (`getString(clé, null)`) et `try/catch` par vol |
| Animation figée à chaque clic droit | Requête réseau dans le fil JavaFX | `Runnable` + `Thread` + `Platform.runLater` |
| Risque de publier la clé API | `apikey.txt` n'était pas ignoré par Git | Ajout dans `.gitignore`, vérifié avec `git check-ignore -v apikey.txt` |
| `NullPointerException` dans `JsonFlightFillerOracle` après plusieurs tests | Quota mensuel de l'API atteint : la réponse contient une erreur et pas de tableau `data` | Si `data` est absent, affichage du code et du message d'erreur de l'API, puis liste de vols vide |

## Conclusion : les principaux concepts à retenir

- **Classes, objets et encapsulation** : attributs privés, accesseurs, `toString`, et relations entre classes (`World` contient des `Aeroport`, un `Flight` référence deux `Aeroport`).
- **Héritage** : `Earth` hérite de `Group` et `Interface` de `Application`, avec redéfinition de méthodes comme `start`, `handle` et `toString`.
- **Collections** : `ArrayList` pour les aéroports et les vols, `HashSet` pour éviter les doublons de boules jaunes.
- **Fichiers et expressions régulières** : lecture du CSV avec un découpage hors guillemets.
- **Interface graphique événementielle (JavaFX)** : graphe de scène, caméra, gestionnaires d'événements, conversion d'un clic en latitude et longitude.
- **JSON et API web** : lecture du JSON avec `javax.json`, requête HTTP avec `HttpClient`, gestion des valeurs `null` et des erreurs, protection de la clé API.
- **Programmation concurrente** : `Runnable`, `Thread` et `Platform.runLater` pour ne pas bloquer l'animation.
- **Gestion de version** : Git et GitHub pour suivre l'avancement.
