import TP3D.Aeroport;
import TP3D.World;

public class Main {
    public static void main(String[] args) {
        World w = new World("./airport-codes_no_comma.csv");
        System.out.println("Found " + w.getList().size() + " airports.");
        Aeroport paris = w.findNearestAirport(2.316, 48.866);
        Aeroport cdg = w.findByCode("CDG");
        double distance = w.distance(2.316, 48.866, paris.getLongitude(), paris.getLatitude());
        System.out.println(paris);
        System.out.printf("%.1f km%n", distance);
        double distanceCDG = w.distance(2.316, 48.866, cdg.getLongitude(), cdg.getLatitude());
        System.out.println(cdg);
        System.out.printf("%.1f km%n", distanceCDG);
    }
}