package TP3D;

import java.io.File;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Shape3D;
import javafx.scene.shape.Sphere;

public class Earth extends Group {
    private Shape3D sph;

    public Earth() {
        sph = new Box(400, 400, 400);      // pour revenir à la sphère : new Sphere(300)

        PhongMaterial earthMaterial = new PhongMaterial();
        earthMaterial.setDiffuseMap(new Image(new File("Earth.png").toURI().toString()));
        sph.setMaterial(earthMaterial);

        this.getChildren().add(sph);
    }
}