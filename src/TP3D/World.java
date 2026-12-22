package TP3D;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class World {
    ArrayList<Aeroport> list = new ArrayList<>();

    public World(String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line = br.readLine(); // on saute l'en-tête
            while ((line = br.readLine()) != null) {
                // découpe sur les virgules hors guillemets
                String[] t = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                if (t.length < 12) continue;

                // on ne garde que les grands aéroports
                if (!t[1].equals("large_airport")) continue;

                String iata = t[9].trim();
                String name = t[2].replace("\"", "");
                String country = t[5];
                String[] coord = t[11].replace("\"", "").split(",");
                double longitude = Double.parseDouble(coord[0].trim());
                double latitude = Double.parseDouble(coord[1].trim());

                list.add(new Aeroport(iata, name, country, latitude, longitude));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Aeroport> getList() {
        return list;
    }

    // Recherche par code IATA exact
    public Aeroport findByCode(String code) {
        for (Aeroport a : list) {
            if (a.getIATA().equals(code)) {
                return a;
            }
        }
        return null;
    }

    // Aéroport le plus proche du point (longitude, latitude)
    public Aeroport findNearestAirport(double longitude, double latitude) {
        Aeroport nearest = null;
        double min = Double.MAX_VALUE;
        for (Aeroport a : list) {
            double d = distance(longitude, latitude, a.getLongitude(), a.getLatitude());
            if (d < min) {
                min = d;
                nearest = a;
            }
        }
        return nearest;
    }

    // Distance en km entre deux points (longitude, latitude)
    private double distance(double lon1, double lat1, double lon2, double lat2) {
        Aeroport p1 = new Aeroport("", "", "", lat1, lon1);
        Aeroport p2 = new Aeroport("", "", "", lat2, lon2);
        return p1.calculDistance(p2);
    }

    // Test de la classe World (listing 3 du sujet)
    public static void main(String[] args) {
        World w = new World("airport-codes_no_comma.csv");
        System.out.println("Found " + w.getList().size() + " airports.");
        Aeroport paris = w.findNearestAirport(2.316, 48.866);
        Aeroport cdg = w.findByCode("CDG");
        double distance = w.distance(2.316, 48.866, paris.getLongitude(), paris.getLatitude());
        System.out.println(paris);
        System.out.println(distance);
        double distanceCDG = w.distance(2.316, 48.866, cdg.getLongitude(), cdg.getLatitude());
        System.out.println(cdg);
        System.out.println(distanceCDG);
    }
}