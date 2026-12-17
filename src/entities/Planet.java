package entities;

import org.lwjgl.util.vector.Vector3f;

import models.TexturedModel;

//  un cuerpo que orbita alrededor de un centro y gira sobre su propio eje
public class Planet extends Entity {

    private Entity center;        // alrededor de qué gira  origen el Sol)
    private float orbitRadius;    // distancia al centro
    private float orbitSpeed;     // grados que avanza en su órbita por cuadro (traslación)
    private float spinSpeed;      // grados que gira sobre su eje por cuadro (rotación)
    private float orbitAngle;     // ángulo actual dentro de la órbita

    public Planet(TexturedModel model, float radius, float orbitRadius, float orbitSpeed,
            float spinSpeed, float axialTilt, float startAngle, Entity center) {
        // rotX = inclinación del eje; rotY = giro sobre el eje; escala = radio (la esfera mide 1)
        super(model, new Vector3f(0, 0, 0), axialTilt, 0, 0, radius);
        this.orbitRadius = orbitRadius;
        this.orbitSpeed = orbitSpeed;
        this.spinSpeed = spinSpeed;
        this.orbitAngle = startAngle;
        this.center = center;
        updatePosition();
    }

    public void update() {
        update(1f);
    }

    // Proyecto final: timeScale acelera, frena o pausa (0) la simulación
    public void update(float timeScale) {
        orbitAngle += orbitSpeed * timeScale;           // traslación
        increaseRotation(0, spinSpeed * timeScale, 0);  // rotación sobre su eje
        updatePosition();
    }

    public float getOrbitRadius() { return orbitRadius; }

    private void updatePosition() {
        float cx = 0, cy = 0, cz = 0;
        if (center != null) {
            cx = center.getPosition().x;
            cy = center.getPosition().y;
            cz = center.getPosition().z;
        }
        double rad = Math.toRadians(orbitAngle);
        // círculo en el plano XZ; z negativo para girar en sentido antihorario visto desde arriba
        getPosition().x = cx + (float) (orbitRadius * Math.cos(rad));
        getPosition().y = cy;
        getPosition().z = cz - (float) (orbitRadius * Math.sin(rad));
    }
}
