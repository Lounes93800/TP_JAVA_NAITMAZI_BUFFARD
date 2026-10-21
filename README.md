# TP Java : Globe 3D des vols (TP3D)

Projet Java réalisé dans le cadre des TP de Java de l'ENSEA.
Auteurs : NAITMAZI, BUFFARD

L'objectif du projet est d'afficher un globe terrestre en 3D (JavaFX), de retrouver l'aéroport le plus proche d'un point cliqué, puis d'afficher les vols qui y arrivent.

## Avancement

| Séance | Contenu | État |
|---|---|---|
| 1 | Classes de base et lecture du fichier CSV (`Aeroport`, `World`) | Terminée |
| 2 | Interface JavaFX : fenêtre, globe, caméra, zoom, texture (`Interface`, `Earth`) | Terminée |
| 3 | Clic sur le globe et aéroport le plus proche | À venir |
| 4 | Vols et récupération JSON (`Flight`, `JsonFlightFillerOracle`) | À venir |

## Séance 1 : classes de base et lecture du CSV

- **`Aeroport`** : modélise un aéroport (code IATA, nom, pays, latitude, longitude).
  - `toString()` surchargée pour l'affichage.
  - `calculDistance(Aeroport a)` : distance en km entre deux aéroports.
- **`World`** : contient la liste des aéroports, construite par lecture du fichier CSV.
  - Seuls les aéroports de type `large_airport` sont conservés (616 aéroports).
  - `findByCode(String code)` : recherche par code IATA exact (renvoie `null` si absent).
  - `findNearestAirport(double longitude, double latitude)` : renvoie l'aéroport le plus proche d'un point GPS.
  - `distance(...)` : distance en km entre deux points GPS.

### Calcul de la distance

On utilise la norme donnée dans l'énoncé, avec Θ la latitude et Φ la longitude :

```
norme = (Θ2 - Θ1)² + ((Φ2 - Φ1) · cos((Θ2 + Θ1) / 2))²
```

Les écarts sont convertis en radians, puis on prend la racine carrée de la norme et on la multiplie par le rayon de la Terre (6371 km) pour obtenir une distance en kilomètres.

### Points d'attention sur le CSV

- Les coordonnées sont entre guillemets, dans l'ordre **longitude, latitude**.
- Certaines lignes contiennent une virgule non protégée dans le nom de l'aéroport. Elles sont décalées mais ne concernent aucun grand aéroport : le filtre `large_airport` les écarte.
- Dix grands aéroports n'ont pas de code IATA : ils sont dans la liste mais ne peuvent pas être trouvés par `findByCode`.

### Test

Le `Main` reprend le test de l'énoncé (point de latitude 48.866 et longitude 2.316) :

```
Found 616 airports.
Paris-Orly Airport (ORY), FR [48.7233333, 2.3794444]
16,5 km
Charles de Gaulle International Airport (CDG), FR [49.012798, 2.55]
23,6 km
```

L'aéroport le plus proche de Paris est bien Orly (`ORY`).

## Séance 2 (fait à la maison) : interface JavaFX

### Ce qui a été fait

- **`Earth`** (étend `Group`) : contient un objet `sph` de type `Sphere` de rayon 300 pixels, ajouté au groupe avec `getChildren().add(sph)`.
  - Une texture de la Terre est appliquée avec un `PhongMaterial` : `setDiffuseMap` charge l'image `Earth.png`, puis `setMaterial` l'applique à la sphère.
  - Test facultatif : remplacement de la sphère par un cube (`Box`) pour observer le placage de la texture.
- **`Interface`** (étend `Application`) : fenêtre JavaFX contenant un objet `Earth` à la place du `Group` de base.
  - Caméra `PerspectiveCamera` reculée de 1000 pixels (`setTranslateZ(-1000)`), avec `NearClip` à 0.1, `FarClip` à 2000 et un champ de vision de 35 degrés.
  - Un clic affiche dans la console la position de la souris dans la scène.
  - Zoom à la molette de la souris, avec des limites de distance pour ne pas traverser la Terre.

### Pourquoi la caméra est nécessaire

Sans caméra, la sphère est centrée sur le point (0, 0), c'est-à-dire le coin supérieur gauche de la fenêtre : on n'en voit qu'un quart de cercle. La `PerspectiveCamera` recule la vue et la centre sur l'origine.

## Structure du projet

```
TP_JAVA_NAITMAZI_BUFFARD
├── src
│   ├── Main.java
│   └── TP3D
│       ├── Aeroport.java
│       ├── World.java
│       ├── Interface.java
│       └── Earth.java
├── airport-codes_no_comma.csv
├── Earth.png
└── README.md
```

Le fichier CSV et l'image `Earth.png` (fournie sur Moodle) sont à la racine du projet.

## Lancer le programme

Prérequis : JDK 11 ou plus (développé avec OpenJDK 25), IntelliJ IDEA.

### Test de la séance 1

Lancer la classe `Main`.

### Interface JavaFX (séance 2)

JavaFX n'est pas inclus dans le JDK. Il faut :

1. Télécharger le SDK JavaFX (Windows, x64, SDK) sur https://gluonhq.com/products/javafx/ et le dézipper (développé avec la version 27.0.1).
2. Dans IntelliJ : *File > Project Structure > Libraries > + > Java*, puis choisir le dossier `lib` du SDK.
3. Créer une configuration d'exécution pour la classe `TP3D.Interface` et ajouter dans *VM options* (en adaptant le chemin) :

```
--module-path "C:\chemin\vers\javafx-sdk\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics
```

Le dernier paramètre est facultatif : il supprime les avertissements de Java sur l'accès au code natif.

### Utilisation

- **Molette de la souris** : zoom avant et arrière.
- **Clic gauche** : affiche les coordonnées du clic dans la console.

## Prochaines étapes

- Convertir la position du clic en latitude et longitude pour appeler `findNearestAirport`.
- Afficher l'aéroport le plus proche en rouge sur le globe.
- Créer la classe `Flight`, puis la lecture des vols en JSON, et afficher en jaune les aéroports d'origine.
