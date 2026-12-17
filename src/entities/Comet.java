package entities;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.util.vector.Vector3f;

import models.TexturedModel;
import toolbox.Maths;

// Proyecto final: cometa con órbita elíptica (segunda ley de Kepler: va más rápido cerca del Sol).
// Tiene núcleo de hielo, coma (nube brillante) y dos colas:
//   - cola iónica (azul): siempre apunta directo en contra del Sol
//   - cola de polvo (blanca): se curva hacia atrás de la trayectoria
// Las colas crecen cuando el cometa se acerca al Sol.
public class Comet extends Entity {

    private float semiMajor, eccentricity, inclination, node;
    private float trueAnomaly;            // ángulo dentro de la órbita (radianes)
    private float angularMomentum;        // h: constante -> dθ/dt = h / r²

    private Entity coma, ionTail, dustTail;
    private Vector3f lastPosition = new Vector3f();
    private List<Entity> parts = new ArrayList<Entity>();

    public Comet(TexturedModel nucleus, TexturedModel comaModel, TexturedModel ionModel, TexturedModel dustModel,
            float semiMajor, float eccentricity, float inclinationDeg, float nodeDeg, float startDeg) {
        super(nucleus, new Vector3f(), 0, 0, 0, 0.3f);
        this.semiMajor = semiMajor;
        this.eccentricity = eccentricity;
        this.inclination = (float) Math.toRadians(inclinationDeg);
        this.node = (float) Math.toRadians(nodeDeg);
        this.trueAnomaly = (float) Math.toRadians(startDeg);
        float perihelion = semiMajor * (1 - eccentricity);
        angularMomentum = 0.012f * perihelion * perihelion;  // ~0.7 grados/cuadro en el perihelio

        coma = new Entity(comaModel, new Vector3f(), 0, 0, 0, 1);
        ionTail = new Entity(ionModel, new Vector3f(), 0, 0, 0, 1);
        dustTail = new Entity(dustModel, new Vector3f(), 0, 0, 0, 1);
        parts.add(this);
        parts.add(coma);
        parts.add(ionTail);
        parts.add(dustTail);
        updatePosition();
        lastPosition.set(getPosition());
    }

    public void update(float timeScale, Vector3f cameraPosition) {
        lastPosition.set(getPosition());
        float r = currentRadius();
        trueAnomaly += angularMomentum / (r * r) * timeScale;
        increaseRotation(0.5f * timeScale, 0.8f * timeScale, 0);
        updatePosition();

        Vector3f pos = getPosition();
        r = pos.length();

        // Cola iónica: en contra del Sol
        Vector3f antiSun = new Vector3f(pos);
        antiSun.normalise();
        float tailLength = Math.max(0.2f, Math.min(20f, 150f / r));
        ionTail.setPosition(pos);
        ionTail.setScale(tailLength);
        Maths.pointYAxis(ionTail, antiSun);

        // Cola de polvo: mezcla entre "contra el Sol" y "hacia atrás de donde viene"
        Vector3f back = Vector3f.sub(lastPosition, pos, null);
        Vector3f dustDir = new Vector3f(antiSun);
        if (back.length() > 1e-5f) {
            back.normalise();
            back.scale(0.6f);
            Vector3f.add(dustDir, back, dustDir);
        }
        dustTail.setPosition(pos);
        dustTail.setScale(tailLength * 0.75f);
        Maths.pointYAxis(dustTail, dustDir);

        // Coma: disco que siempre mira a la cámara
        coma.setPosition(pos);
        coma.setScale(0.5f + Math.min(2.5f, 12f / r));
        Maths.pointYAxis(coma, Vector3f.sub(cameraPosition, pos, null));
    }

    private float currentRadius() {
        double p = semiMajor * (1 - eccentricity * eccentricity);
        return (float) (p / (1 + eccentricity * Math.cos(trueAnomaly)));
    }

    private void updatePosition() {
        float r = currentRadius();
        // punto en el plano de la órbita
        double x = r * Math.cos(trueAnomaly);
        double z = -r * Math.sin(trueAnomaly);
        // inclinar el plano (giro en X) y orientarlo (giro en Y)
        double y = -z * Math.sin(inclination);
        z = z * Math.cos(inclination);
        double xr = x * Math.cos(node) + z * Math.sin(node);
        double zr = -x * Math.sin(node) + z * Math.cos(node);
        getPosition().set((float) xr, (float) y, (float) zr);
    }

    public List<Entity> getParts() {
        return parts;
    }
}
