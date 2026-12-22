package TP3D;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;

public class Interface extends Application {

    // true : interroge l'API en ligne (1 requête par clic droit, quota limité)
    // false : lit test.txt, pour développer sans consommer le quota
    private static final boolean LIVE = false;

    ArrayList<Flight> listOfFlight = new ArrayList<>();   // vols de la dernière requête
    Translate tz = new Translate(0, 0, 0);                // translation supplémentaire de la caméra sur Z (zoom)
    private double mousePosX;
    private double mousePosY;
    private final HttpClient client = HttpClient.newHttpClient();
    private int requestCount = 0;   // numéro de la dernière requête lancée

    @Override
    public void start(Stage primaryStage) throws Exception {

        World w = new World("airport-codes_no_comma.csv");

        primaryStage.setTitle("Hello world");
        Earth root = new Earth();
        Pane pane = new Pane(root);
        pane.setPickOnBounds(false);   // le Pane ne capte plus les clics : ils vont à la sphère
        Scene theScene = new Scene(pane, 600, 400, true);

        // Caméra (listing 5 du sujet) ; tz est ajoutée à ses transformations pour le zoom
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-1000);
        camera.getTransforms().add(tz);
        camera.setNearClip(0.1);
        camera.setFarClip(2000.0);
        camera.setFieldOfView(35);
        theScene.setCamera(camera);

        // Souris
        theScene.addEventHandler(MouseEvent.ANY, event -> {
            if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
                if (event.isPrimaryButtonDown()) {
                    System.out.println("Clicked on : (" + mousePosX + ", " + mousePosY + ")");
                }
            }

            // Zoom : on glisse avec le bouton gauche enfoncé (vers le haut = on s'approche)
            if (event.getEventType() == MouseEvent.MOUSE_DRAGGED && event.isPrimaryButtonDown()) {
                double z = tz.getZ() - (event.getSceneY() - mousePosY);
                tz.setZ(Math.max(-800, Math.min(600, z)));   // caméra entre -1800 et -400 : ni trop près, ni trop loin
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
            }

            // Clic droit : aéroport le plus proche du point cliqué
            if (event.getEventType() == MouseEvent.MOUSE_PRESSED
                    && event.isSecondaryButtonDown()) {
                PickResult pickResult = event.getPickResult();
                // On ne garde que les clics sur la Terre (pas sur une petite boule)
                if (pickResult.getIntersectedNode() == root.getEarth()) {
                    Point2D uv = pickResult.getIntersectedTexCoord();
                    if (uv != null) {
                        double latitude = 180 * (0.5 - uv.getY());
                        double longitude = 360 * (uv.getX() - 0.5);
                        System.out.printf("Latitude : %.2f, Longitude : %.2f%n", latitude, longitude);

                        Aeroport nearest = w.findNearestAirport(longitude, latitude);
                        System.out.println("Aéroport le plus proche : " + nearest);
                        root.displayRedSphere(nearest);

                        // Vols vers cet aéroport : aéroports de départ en jaune
                        displayDepartures(root, w, nearest);
                    }
                }
            }
        });

        // En plus du glisser demandé par le sujet : zoom à la molette
        theScene.addEventHandler(ScrollEvent.SCROLL, event -> {
            double z = tz.getZ() + event.getDeltaY();
            tz.setZ(Math.max(-800, Math.min(600, z)));
        });

        primaryStage.setScene(theScene);
        primaryStage.show();
    }

    // Récupère (en ligne ou dans test.txt) le JSON des vols à destination de l'aéroport
    private String fetchFlights(String iata) throws Exception {
        if (!LIVE) {
            return Files.readString(Path.of("test.txt"));
        }
        String key = Files.readString(Path.of("apikey.txt")).trim();
        String url = "http://api.aviationstack.com/v1/flights?access_key=" + key + "&arr_iata=" + iata;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    // Tâche exécutée dans un fil à part : requête réseau et lecture du JSON.
    // Elle ne touche à l'affichage que par Platform.runLater (fil JavaFX).
    private class FlightRequest implements Runnable {
        private final Earth earth;
        private final World world;
        private final String iata;
        private final int id;   // numéro de la requête

        FlightRequest(Earth earth, World world, String iata, int id) {
            this.earth = earth;
            this.world = world;
            this.iata = iata;
            this.id = id;
        }

        @Override
        public void run() {
            try {
                String json = fetchFlights(iata);
                JsonFlightFillerOracle filler = new JsonFlightFillerOracle(json, world);
                System.out.println(filler.getList().size() + " vols vers " + iata);

                // L'affichage ne se modifie que depuis le fil JavaFX
                Platform.runLater(() -> {
                    if (id != requestCount) {
                        return;   // un clic plus récent a été fait : on ignore cette réponse
                    }
                    listOfFlight = filler.getList();
                    earth.clearYellowSpheres();   // efface les boules jaunes précédentes
                    HashSet<String> seen = new HashSet<>();
                    for (Flight f : listOfFlight) {
                        Aeroport dep = f.getDeparture();
                        if (dep != null && seen.add(dep.getIATA())) {   // une boule par aéroport
                            earth.displayYellowSphere(dep);
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Affiche en jaune les aéroports de départ des vols à destination de arrival
    private void displayDepartures(Earth earth, World w, Aeroport arrival) {
        String iata = arrival.getIATA();
        if (iata == null || iata.isEmpty()) {
            return;   // certains grands aéroports n'ont pas de code IATA dans le fichier
        }

        int id = ++requestCount;   // numéro de cette requête (on est dans le fil JavaFX)

        Thread thread = new Thread(new FlightRequest(earth, w, iata, id));
        thread.setDaemon(true);   // ne retient pas le programme à la fermeture de la fenêtre
        thread.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}