package entities;

import java.util.Random;

import org.lwjgl.util.vector.Vector3f;

import models.TexturedModel;

// Proyecto final: una roca del cinturón de asteroides.
// Orbita al Sol (más lento entre más lejos, como dice Kepler) y da vueltas sin control (tumbling).
public class Asteroid extends Entity {

    private float orbitRadius, orbitAngle, orbitSpeed, height;
    private float spinX, spinY, spinZ;

    public Asteroid(TexturedModel model, Random random, float innerRadius, float outerRadius) {
        super(model, new Vector3f(), random.nextFloat() * 360, random.nextFloat() * 360, random.nextFloat() * 360, 1);
        // más rocas en el centro del cinturón que en las orillas
        float t = (random.nextFloat() + random.nextFloat() + random.nextFloat()) / 3f;
        orbitRadius = innerRadius + (outerRadius - innerRadius) * t;
        orbitAngle = random.nextFloat() * 360;
        // Kepler: velocidad angular ~ r^(-3/2). Marte (r=24) avanza 0.20 grados/cuadro
        orbitSpeed = 0.20f * (float) Math.pow(24.0 / orbitRadius, 1.5);
        height = (float) random.nextGaussian() * 0.6f;
        // tamaños: muchas piedras chicas y pocas grandes
        setScale(0.06f + 0.30f * (float) Math.pow(random.nextFloat(), 4));
        spinX = (random.nextFloat() - 0.5f) * 3;
        spinY = (random.nextFloat() - 0.5f) * 3;
        spinZ = (random.nextFloat() - 0.5f) * 3;
        updatePosition();
    }

    public void update(float timeScale) {
        orbitAngle += orbitSpeed * timeScale;
        increaseRotation(spinX * timeScale, spinY * timeScale, spinZ * timeScale);
        updatePosition();
    }

    private void updatePosition() {
        double rad = Math.toRadians(orbitAngle);
        getPosition().set((float) (orbitRadius * Math.cos(rad)), height, (float) (-orbitRadius * Math.sin(rad)));
    }
}
