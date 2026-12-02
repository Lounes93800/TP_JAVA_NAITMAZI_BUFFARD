import TP3D.JsonFlightFillerOracle;
import TP3D.World;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        World w = new World("airport-codes_no_comma.csv");

        // La clé est lue dans apikey.txt (fichier ignoré par Git)
        String key = Files.readString(Path.of("apikey.txt")).trim();

        // Requête : les vols à destination d'Orly
        String url = "http://api.aviationstack.com/v1/flights?access_key=" + key + "&arr_iata=ORY";
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        // send() attend la réponse : le programme est bloqué pendant ce temps
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Code HTTP : " + response.statusCode());
        String body = response.body();
        System.out.println(body.substring(0, Math.min(200, body.length())));

        // Analyse de la réponse comme pour test.txt
        JsonFlightFillerOracle filler = new JsonFlightFillerOracle(body, w);
        System.out.println(filler.getList().size() + " vols");
        filler.displayFlight();
    }
}