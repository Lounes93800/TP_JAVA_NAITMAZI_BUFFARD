import TP3D.JsonFlightFillerOracle;
import TP3D.World;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        World w = new World("airport-codes_no_comma.csv");
        String json = Files.readString(Path.of("test.txt"));
        JsonFlightFillerOracle filler = new JsonFlightFillerOracle(json, w);
        System.out.println(filler.getList().size() + " vols");
        filler.displayFlight();
    }
}