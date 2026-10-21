# TP Java : Globe 3D des vols (TP3D)

Projet Java réalisé dans le cadre des TP de Java de l'ENSEA.
Auteurs : NAITMAZI, BUFFARD

L'objectif du projet est d'afficher un globe terrestre en 3D (JavaFX), de retrouver l'aéroport le plus proche d'un point cliqué, puis d'afficher les vols qui y arrivent.

## Avancement

| Séance | Contenu | État |
|---|---|---|
| 1 | Classes de base et lecture du fichier CSV (`Aeroport`, `World`) | Terminée |
| 2 | Interface JavaFX (`Interface`) | À venir |
| 3 | Vols et récupération JSON (`Flight`, `JsonFlightFillerOracle`) | À venir |
| 4 | Globe 3D (`Earth`) | À venir |

## Séance 1 : classes de base et lecture du CSV

### Ce qui a été fait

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

Pour obtenir une distance en kilomètres, les écarts sont convertis en radians, puis on prend la racine carrée de la norme et on multiplie par le rayon de la Terre (6371 km).

### Points d'attention

- Dans le CSV, les coordonnées sont entre guillemets, dans l'ordre **longitude, latitude**.
- Certaines lignes contiennent une virgule non protégée dans le nom de l'aéroport. Ces lignes sont décalées mais ne concernent aucun grand aéroport, donc elles sont ignorées par le filtre `large_airport`.
- Dix grands aéroports du fichier n'ont pas de code IATA : ils sont dans la liste mais ne peuvent pas être trouvés par `findByCode`.

## Structure du projet

```
TP_JAVA_NAITMAZI_BUFFARD
├── src
│   ├── Main.java
│   └── TP3D
│       ├── Aeroport.java
│       └── World.java
├── airport-codes_no_comma.csv
└── README.md
```

Le fichier `airport-codes_no_comma.csv` est placé à la racine du projet.

## Lancer le programme

Prérequis : JDK 11 ou plus (développé avec OpenJDK 25), IntelliJ IDEA.

1. Ouvrir le projet dans IntelliJ.
2. Lancer la classe `Main`.

Le chemin du CSV est relatif à la racine du projet : `./airport-codes_no_comma.csv`.

## Test

Le `Main` reprend le test fourni dans l'énoncé : recherche de l'aéroport le plus proche de Paris (latitude 48.866, longitude 2.316) et de l'aéroport `CDG`.

Résultat obtenu :

```
Found 616 airports.
Paris-Orly Airport (ORY), FR [48.7233333, 2.3794444]
16,5 km
Charles de Gaulle International Airport (CDG), FR [49.012798, 2.55]
23,6 km
```

L'aéroport le plus proche de Paris est bien Orly (`ORY`), conformément à l'énoncé.

## Prochaines étapes

- Ajouter JavaFX au projet et créer la classe `Interface` (fenêtre).
- Créer la classe `Flight`, puis la lecture des vols en JSON.
- Construire le globe 3D (`Earth`) et gérer le clic pour afficher l'aéroport le plus proche.
