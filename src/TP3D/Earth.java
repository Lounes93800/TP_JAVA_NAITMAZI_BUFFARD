package TP3D;

import java.io.File;
import java.util.ArrayList;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;

public class Earth extends Group {
    private static final double R = 300;               // rayon de la Terre
    private static final double SECONDS_PER_TURN = 15; // durée d'un tour

    private Sphere sph;
    private Rotate ry;
    private ArrayList<Sphere> yellowSphere = new ArrayList<>();   // boules jaunes affichées

    public Earth() {
        sph = new Sphere(R);

        PhongMaterial earthMaterial = new PhongMaterial();
        earthMaterial.setDiffuseMap(new Image(new File("Earth.png").toURI().toString()));
        sph.setMaterial(earthMaterial);

        this.getChildren().add(sph);

        // Rotation autour de l'axe Y
        ry = new Rotate();
        ry.setAxis(Rotate.Y_AXIS);
        this.getTransforms().add(ry);

        AnimationTimer animationTimer = new AnimationTimer() {
            @Override
            public void handle(long time) {
                ry.setAngle(-time * 360.0 / (SECONDS_PER_TURN * 1_000_000_000.0));
            }
        };
        animationTimer.start();
    }

    // Petite sphère (rayon 2) placée sur l'aéroport a
    public Sphere createSphere(Aeroport a, Color color) {
        // Correction de latitude : la texture de la sphère JavaFX est linéaire en sin(latitude)
        double theta = Math.asin(a.getLatitude() / 90.0);
        double phi = Math.toRadians(a.getLongitude());

        Sphere s = new Sphere(2);
        s.setTranslateX(R * Math.cos(theta) * Math.sin(phi));
        s.setTranslateY(-R * Math.sin(theta));
        s.setTranslateZ(-R * Math.cos(theta) * Math.cos(phi));

        PhongMaterial m = new PhongMaterial();
        m.setDiffuseColor(color);
        s.setMaterial(m);
        return s;
    }

    // Affiche une boule rouge sur l'aéroport a
    public void displayRedSphere(Aeroport a) {
        this.getChildren().add(createSphere(a, Color.RED));
    }

    // Affiche une boule jaune sur l'aéroport a (aéroport d'origine d'un vol)
    public void displayYellowSphere(Aeroport a) {
        Sphere s = createSphere(a, Color.YELLOW);
        yellowSphere.add(s);
        this.getChildren().add(s);
    }

    // Renvoie la sphère qui représente la Terre (sans les boules des aéroports)
    public Sphere getEarth() {
        return sph;
    }

    // Efface toutes les boules jaunes
    public void clearYellowSpheres() {
        this.getChildren().removeAll(yellowSphere);
        yellowSphere.clear();
    }
}