package TP3D;

public class Aeroport {
    private String IATA;
    private String Name;
    private String country;
    private double latitude;
    private double longitude;

    public Aeroport(String IATA, String name, String country, double latitude, double longitude) {
        this.IATA = IATA;
        this.Name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getIATA() {
        return IATA;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return Name + " (" + IATA + "), " + country
                + " [" + latitude + ", " + longitude + "]";
    }
    // Distance en km entre cet aéroport et l'aéroport a
    public double calculDistance(Aeroport a) {
        double dLat = Math.toRadians(a.latitude - this.latitude);
        double dLon = Math.toRadians(a.longitude - this.longitude)
                * Math.cos(Math.toRadians((a.latitude + this.latitude) / 2));
        return 6371 * Math.sqrt(dLat * dLat + dLon * dLon);
    }


}