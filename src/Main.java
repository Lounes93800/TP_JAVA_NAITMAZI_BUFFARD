import TP3D.Flight;
import TP3D.World;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        World w = new World("airport-codes_no_comma.csv");
        Flight f = new Flight("AF", "Air France", 1234,
                w.findByCode("CDG"), LocalDateTime.of(2026, 12, 2, 8, 0),
                w.findByCode("JFK"), LocalDateTime.of(2026, 12, 2, 15, 30));
        System.out.println(f);
    }
}