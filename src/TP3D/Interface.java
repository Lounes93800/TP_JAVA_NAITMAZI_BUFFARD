package TP3D;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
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
import javafx.stage.Stage;

public class Interface extends Application {

    // true : interroge l'API en ligne (1 requête par clic droit, quota limité)
    // false : lit test.txt, pour développer sans consommer le quota
    private static final boolean LIVE = false;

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

        // Caméra
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-1000);
        camera.setNearClip(0.1);
        camera.setFarClip(2000.0);
        camera.setFieldOfView(35);
        theScene.setCamera(camera);

        // Clics de souris
        theScene.addEventHandler(MouseEvent.ANY, event -> {
            if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
                if (event.isPrimaryButtonDown()) {
                    System.out.println("Clicked on : (" + mousePosX + ", " + mousePosY + ")");
                }
            }

            // Clic droit : aéroport le plus proche du point cliqué
            if (event.getEventType() == MouseEvent.MOUSE_PRESSED
                    && event.isSecondaryButtonDown()) {
                PickResult pickResult = event.getPickResult();
                if (pickResult.getIntersectedNode() != null) {
                    Point2D uv = pickResult.getIntersectedTexCoord();
                    if (uv != null) {   // null si le clic est à côté du globe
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

        // Zoom à la molette
        theScene.addEventHandler(ScrollEvent.SCROLL, event -> {
            double z = camera.getTranslateZ() + event.getDeltaY();
            z = Math.max(-1800, Math.min(-400, z));   // ni trop près, ni trop loin
            camera.setTranslateZ(z);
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

    // Affiche en jaune les aéroports de départ des vols à destination de arrival.
    // La partie lente (réseau) tourne dans un autre fil pour ne pas figer l'animation.
    private void displayDepartures(Earth earth, World w, Aeroport arrival) {
        String iata = arrival.getIATA();
        if (iata == null || iata.isEmpty()) {
            return;   // certains grands aéroports n'ont pas de code IATA dans le fichier
        }

        final int id = ++requestCount;   // numéro de cette requête (on est dans le fil JavaFX)

        // Tâche exécutée à part : requête réseau et lecture du JSON
        Runnable task = () -> {
            try {
                String json = fetchFlights(iata);
                JsonFlightFillerOracle filler = new JsonFlightFillerOracle(json, w);
                System.out.println(filler.getList().size() + " vols vers " + iata);

                // L'affichage ne se modifie que depuis le fil JavaFX
                Platform.runLater(() -> {
                    if (id != requestCount) {
                        return;   // un clic plus récent a été fait : on ignore cette réponse
                    }
                    earth.clearYellowSpheres();   // efface les boules jaunes précédentes
                    HashSet<String> seen = new HashSet<>();
                    for (Flight f : filler.getList()) {
                        Aeroport dep = f.getDeparture();
                        if (dep != null && seen.add(dep.getIATA())) {   // une boule par aéroport
                            earth.displayYellowSphere(dep);
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        };

        Thread thread = new Thread(task);
        thread.setDaemon(true);   // ne retient pas le programme à la fermeture de la fenêtre
        thread.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}