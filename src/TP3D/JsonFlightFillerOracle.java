package TP3D;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonReader;
import javax.json.JsonValue;

public class JsonFlightFillerOracle {
    private ArrayList<Flight> list = new ArrayList<>();

    public JsonFlightFillerOracle(String jsonString, World w) {
        try {
            InputStream is = new ByteArrayInputStream(jsonString.getBytes(StandardCharsets.UTF_8));
            JsonReader rdr = Json.createReader(is);
            JsonObject obj = rdr.readObject();
            JsonArray results = obj.getJsonArray("data");
            if (results == null) {
                // Pas de "data" : l'API a renvoyé une erreur (quota dépassé, clé invalide...)
                JsonObject error = object(obj, "error");
                System.out.println("Erreur de l'API : " + text(error, "code")
                        + " - " + text(error, "message"));
                return;
            }
            for (JsonObject result : results.getValuesAs(JsonObject.class)) {
                try {
                    JsonObject dep = object(result, "departure");
                    JsonObject arr = object(result, "arrival");
                    JsonObject airline = object(result, "airline");
                    JsonObject flight = object(result, "flight");

                    // Les aéroports sont cherchés dans World par leur code IATA
                    // (null si l'aéroport n'est pas un large_airport)
                    Aeroport departure = w.findByCode(text(dep, "iata"));
                    Aeroport arrival = w.findByCode(text(arr, "iata"));

                    LocalDateTime departureTime = dateTime(text(dep, "scheduled"));
                    LocalDateTime arrivalTime = dateTime(text(arr, "scheduled"));

                    String number = text(flight, "number");
                    int n = (number != null && number.matches("\\d+")) ? Integer.parseInt(number) : 0;

                    list.add(new Flight(
                            text(airline, "iata"),
                            text(airline, "name"),
                            n,
                            departure, departureTime,
                            arrival, arrivalTime));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Sous-objet JSON, ou null s'il est absent ou vide ("null" dans le JSON)
    private static JsonObject object(JsonObject o, String key) {
        if (o == null) return null;
        JsonValue v = o.get(key);
        return (v instanceof JsonObject) ? (JsonObject) v : null;
    }

    // Texte d'un champ, ou null s'il est absent ou vide ("null" dans le JSON)
    private static String text(JsonObject o, String key) {
        if (o == null) return null;
        return o.getString(key, null);
    }

    // "2026-12-02T15:15:00+00:00" -> date et heure, ou null si absent
    private static LocalDateTime dateTime(String s) {
        return (s == null) ? null : OffsetDateTime.parse(s).toLocalDateTime();
    }

    public ArrayList<Flight> getList() {
        return list;
    }

    // Affiche tous les vols dans la console
    public void displayFlight() {
        for (Flight f : list) {
            System.out.println(f);
        }
    }

    // Test avec le fichier à plat test.txt (listing 10 du sujet)
    public static void main(String[] args) {
        try {
            World w = new World("airport-codes_no_comma.csv");
            String test = Files.readString(Path.of("test.txt"));
            JsonFlightFillerOracle jSonFlightFiller = new JsonFlightFillerOracle(test, w);
            System.out.println(jSonFlightFiller.getList().size() + " vols lus");
            jSonFlightFiller.displayFlight();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}