package TP3D;

import javafx.application.Application;
import javafx.geometry.Point2D;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class Interface extends Application {

    private double mousePosX;
    private double mousePosY;

    @Override
    public void start(Stage primaryStage) throws Exception {

        World w = new World("airport-codes_no_comma.csv");

        primaryStage.setTitle("Hello world");
        Earth root = new Earth();
        root.displayRedSphere(w.findByCode("CDG"));   // Paris
        root.displayRedSphere(w.findByCode("JFK"));   // New York
        root.displayRedSphere(w.findByCode("SYD"));   // Sydney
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
                System.out.println("Clicked on : (" + event.getSceneX() + ", " + event.getSceneY() + ")");
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
            }

            // Clic droit : aéroport le plus proche du point cliqué
            if (event.getEventType() == MouseEvent.MOUSE_PRESSED
                    && event.isSecondaryButtonDown()) {
                //System.out.println("Clic droit détecté");
                //PickResult dbg = event.getPickResult();
                //System.out.println("Noeud touché : " + dbg.getIntersectedNode());
                //System.out.println("Coord texture : " + dbg.getIntersectedTexCoord());
                PickResult pickResult = event.getPickResult();
                if (pickResult.getIntersectedNode() != null) {
                    Point2D uv = pickResult.getIntersectedTexCoord();
                    if (uv != null) {
                        double latitude = 180 * (0.5 - uv.getY());
                        double longitude = 360 * (uv.getX() - 0.5);
                        System.out.printf("Latitude : %.2f, Longitude : %.2f%n", latitude, longitude);

                        Aeroport nearest = w.findNearestAirport(longitude, latitude);
                        System.out.println("Aéroport le plus proche : " + nearest);
                        root.displayRedSphere(nearest);
                    }
                }
            }
        });

        // Zoom à la molette
        theScene.addEventHandler(ScrollEvent.SCROLL, event -> {
            double z = camera.getTranslateZ() + event.getDeltaY();
            z = Math.max(-1800, Math.min(-400, z));
            camera.setTranslateZ(z);
        });

        primaryStage.setScene(theScene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}