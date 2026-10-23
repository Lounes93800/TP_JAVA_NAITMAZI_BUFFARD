package TP3D;

import java.io.File;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;

public class Earth extends Group {
    private Sphere sph;
    private Rotate ry;

    public Earth() {
        sph = new Sphere(300);

        PhongMaterial earthMaterial = new PhongMaterial();
        earthMaterial.setDiffuseMap(new Image(new File("Earth.png").toURI().toString()));
        sph.setMaterial(earthMaterial);

        this.getChildren().add(sph);

        // Rotation autour de l'axe Y (centre : 0,0,0)
        ry = new Rotate();
        ry.setAxis(Rotate.Y_AXIS);
        this.getTransforms().add(ry);

        // Animation : un tour en 15 secondes
        AnimationTimer animationTimer = new AnimationTimer() {
            @Override
            public void handle(long time) {
                ry.setAngle(-time * 360.0 / 60_000_000_000.0);
            }
        };
        animationTimer.start();
    }
}