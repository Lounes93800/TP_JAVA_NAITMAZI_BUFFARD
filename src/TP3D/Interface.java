package TP3D;

import javafx.application.Application;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;
import javafx.scene.input.ScrollEvent;

public class Interface extends Application {

    private double mousePosX;
    private double mousePosY;

    @Override
    public void start(Stage primaryStage) throws Exception {

        primaryStage.setTitle("Hello world");
        Earth root = new Earth();                 // Earth remplace le Group
        Pane pane = new Pane(root);
        Scene theScene = new Scene(pane, 600, 400, true);

        // Caméra (Listing 5)
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-1000);
        camera.setNearClip(0.1);
        camera.setFarClip(2000.0);
        camera.setFieldOfView(35);
        theScene.setCamera(camera);

        // Clic et zoom (Listing 6)
        theScene.addEventHandler(MouseEvent.ANY, event -> {
            if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
                System.out.println("Clicked on : (" + event.getSceneX() + ", " + event.getSceneY() + ")");
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
            }
            if (event.getEventType() == MouseEvent.MOUSE_DRAGGED) {
                double dy = event.getSceneY() - mousePosY;
                camera.getTransforms().add(new Translate(0, 0, dy));
                mousePosX = event.getSceneX();
                mousePosY = event.getSceneY();
            }
        });
        // Zoom à la molette
        theScene.addEventHandler(ScrollEvent.SCROLL, event -> {
            double z = camera.getTranslateZ() + event.getDeltaY();
            z = Math.max(-1800, Math.min(-400, z));   // limites : ni trop près, ni trop loin
            camera.setTranslateZ(z);
        });
        primaryStage.setScene(theScene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}