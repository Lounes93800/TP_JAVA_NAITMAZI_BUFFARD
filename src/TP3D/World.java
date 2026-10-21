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

                String iata = t[9].trim();
                // un vrai code IATA = exactement 3 lettres majuscules
                if (!iata.matches("[A-Z]{3}")) continue;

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
}