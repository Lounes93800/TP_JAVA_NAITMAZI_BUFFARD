package TP3D;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonReader;

public class JsonFlightFillerOracle {
    private ArrayList<Flight> list = new ArrayList<>();

    public JsonFlightFillerOracle(String jsonString, World w) {
        try {
            InputStream is = new ByteArrayInputStream(jsonString.getBytes(StandardCharsets.UTF_8));
            JsonReader rdr = Json.createReader(is);
            JsonObject obj = rdr.readObject();
            JsonArray results = obj.getJsonArray("data");
            for (JsonObject result : results.getValuesAs(JsonObject.class)) {
                try {
                    JsonObject dep = result.getJsonObject("departure");
                    JsonObject arr = result.getJsonObject("arrival");
                    JsonObject airline = result.getJsonObject("airline");
                    JsonObject flight = result.getJsonObject("flight");

                    // Les aéroports sont cherchés dans World par leur code IATA
                    Aeroport departure = w.findByCode(dep.getString("iata"));
                    Aeroport arrival = w.findByCode(arr.getString("iata"));
                    if (departure == null || arrival == null) {
                        continue;   // aéroport absent de World (pas un large_airport) : vol ignoré
                    }

                    // "2021-11-29T07:30:00+00:00" -> date et heure
                    LocalDateTime departureTime =
                            OffsetDateTime.parse(dep.getString("scheduled")).toLocalDateTime();
                    LocalDateTime arrivalTime =
                            OffsetDateTime.parse(arr.getString("scheduled")).toLocalDateTime();

                    list.add(new Flight(
                            airline.getString("iata"),
                            airline.getString("name"),
                            Integer.parseInt(flight.getString("number")),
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

    public ArrayList<Flight> getList() {
        return list;
    }

    // Affiche tous les vols dans la console
    public void displayFlight() {
        for (Flight f : list) {
            System.out.println(f);
        }
    }
}