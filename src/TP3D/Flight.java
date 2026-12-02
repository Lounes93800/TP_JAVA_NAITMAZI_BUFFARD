package TP3D;

import java.time.LocalDateTime;

public class Flight {
    private String airLineCode;
    private String airlineName;
    private LocalDateTime arrivalTime;
    private LocalDateTime departureTime;
    private int number;
    private Aeroport arrival;
    private Aeroport departure;

    public Flight(String airLineCode, String airlineName, int number,
                  Aeroport departure, LocalDateTime departureTime,
                  Aeroport arrival, LocalDateTime arrivalTime) {
        this.airLineCode = airLineCode;
        this.airlineName = airlineName;
        this.number = number;
        this.departure = departure;
        this.departureTime = departureTime;
        this.arrival = arrival;
        this.arrivalTime = arrivalTime;
    }

    public Aeroport getArrival() {
        return arrival;
    }

    public Aeroport getDeparture() {
        return departure;
    }

    // Code IATA d'un aéroport, ou "?" s'il est inconnu (absent de la liste de World)
    private String code(Aeroport a) {
        return (a == null) ? "?" : a.getIATA();
    }

    @Override
    public String toString() {
        return airLineCode + number + " (" + airlineName + ") : "
                + code(departure) + " " + departureTime
                + " -> " + code(arrival) + " " + arrivalTime;
    }
}
