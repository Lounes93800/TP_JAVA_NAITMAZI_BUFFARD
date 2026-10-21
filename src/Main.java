import TP3D.World;

public class Main {
    public static void main(String[] args) {
        World w = new World("airport-codes_no_comma.csv");
        System.out.println(w.getList().size() + " aéroports chargés");

        System.out.println(w.findByCode("CDG"));
        System.out.println(w.findByCode("XXX"));
        System.out.println(w.findNearestAirport(48.85, 2.35));
    }
}