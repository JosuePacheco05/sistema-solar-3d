package entities;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

import audio.Source;
import models.TexturedModel;
import toolbox.Maths;

// Proyecto final: platillo volador con un alien adentro.
// Es un objeto "compuesto": varias entidades (casco, cúpula, alien, ojos, luces, haz)
// que se mueven juntas. Cada pieza tiene una posición LOCAL y se transforma con la
// misma matriz que el casco (Maths.createTransformationMatrix, Clase 6).
public class Spaceship {

    // Modelos que comparten todas las naves (se cargan una sola vez)
    public static class Models {
        public TexturedModel hull, dome, alien, eye, lightOn, lightOff, beam;
    }

    private static final int LIGHTS = 10;

    private Models models;
    private Entity anchor;                 // alrededor de qué vuela (null = vuelo libre por el sistema)
    private float radius, height, speed, scale;
    private float angle, time;
    private boolean hasBeam;

    private Entity hull, dome, alien, eyeL, eyeR, beam;
    private Entity[] lights = new Entity[LIGHTS];
    private List<Entity> parts = new ArrayList<Entity>();
    private Source hum;

    public Spaceship(Models models, Entity anchor, float radius, float height, float speed, float scale,
            float startAngle, boolean hasBeam, Source hum, int humBuffer) {
        this.models = models;
        this.anchor = anchor;
        this.radius = radius;
        this.height = height;
        this.speed = speed;
        this.scale = scale;
        this.angle = startAngle;
        this.hasBeam = hasBeam;
        this.hum = hum;

        hull = add(models.hull, 1f);
        dome = add(models.dome, 0.45f);
        alien = add(models.alien, 0.17f);
        eyeL = add(models.eye, 0.05f);
        eyeR = add(models.eye, 0.05f);
        for (int i = 0; i < LIGHTS; i++) lights[i] = add(models.lightOff, 0.045f);
        if (hasBeam) {
            beam = new Entity(models.beam, new Vector3f(), 0, 0, 0, 1);
            parts.add(beam);
        }
        if (hum != null) {
            hum.setLooping(true);
            hum.setVolume(0.7f);
            hum.setPitch(0.85f + startAngle % 0.3f);
            hum.play(humBuffer);
        }
    }

    private Entity add(TexturedModel model, float partScale) {
        Entity e = new Entity(model, new Vector3f(), 0, 0, 0, partScale * scale);
        parts.add(e);
        return e;
    }

    public void update(float timeScale) {
        time += 1f / 120f;                 // reloj propio (las luces parpadean aunque se pause el sistema)
        angle += speed * timeScale;
        double a = Math.toRadians(angle);

        // 1) posición de la nave
        Vector3f pos = new Vector3f();
        if (anchor != null) {
            Vector3f c = anchor.getPosition();
            pos.set(c.x + radius * (float) Math.cos(a),
                    c.y + height + 0.15f * (float) Math.sin(time * 2.1f),
                    c.z - radius * (float) Math.sin(a));
        } else {
            // vuelo libre: curva de Lissajous que pasea entre las órbitas interiores
            pos.set(radius * (float) Math.sin(a * 0.7),
                    height + 3f * (float) Math.sin(a * 0.5),
                    radius * 0.75f * (float) Math.sin(a * 1.1));
        }

        // 2) orientación: el platillo gira sobre sí mismo y se bambolea
        float rotX = 7f * (float) Math.sin(time * 1.3f);
        float rotY = time * 90f;
        float rotZ = 7f * (float) Math.cos(time * 1.7f);
        Matrix4f m = Maths.createTransformationMatrix(pos, rotX, rotY, rotZ, scale);

        place(hull, m, 0, 0, 0, rotX, rotY, rotZ);
        place(dome, m, 0, 0.17f, 0, rotX, rotY, rotZ);
        place(alien, m, 0, 0.36f, 0, rotX, rotY, rotZ);
        place(eyeL, m, -0.07f, 0.39f, 0.13f, rotX, rotY, rotZ);
        place(eyeR, m, 0.07f, 0.39f, 0.13f, rotX, rotY, rotZ);

        // 3) luces del borde: efecto "persecución" (se van encendiendo en círculo)
        int step = (int) (time * 8);
        for (int i = 0; i < LIGHTS; i++) {
            double la = 2 * Math.PI * i / LIGHTS;
            place(lights[i], m, 0.97f * (float) Math.cos(la), 0.0f, -0.97f * (float) Math.sin(la), rotX, rotY, rotZ);
            lights[i].setModel(((i + step) % 3 == 0) ? models.lightOn : models.lightOff);
        }

        // 4) haz abductor: apunta al centro del planeta, se prende 5 s y se apaga 3 s
        if (hasBeam && anchor != null) {
            Vector3f bottom = transform(m, 0, -0.25f, 0);
            Vector3f toPlanet = Vector3f.sub(anchor.getPosition(), bottom, null);
            boolean on = (time % 8f) < 5f;
            float planetRadius = anchor.getScale();
            beam.setPosition(bottom);
            beam.setScale(on ? Math.max(0.1f, toPlanet.length() - planetRadius * 0.9f) : 0f);
            Maths.pointYAxis(beam, toPlanet);
        }

        if (hum != null) hum.setPosition(pos);
    }

    private void place(Entity e, Matrix4f m, float x, float y, float z, float rx, float ry, float rz) {
        e.setPosition(transform(m, x, y, z));
        e.setRotX(rx);
        e.setRotY(ry);
        e.setRotZ(rz);
    }

    private static Vector3f transform(Matrix4f m, float x, float y, float z) {
        Vector4f v = Matrix4f.transform(m, new Vector4f(x, y, z, 1), null);
        return new Vector3f(v.x, v.y, v.z);
    }

    public Entity getHull() { return hull; }
    public List<Entity> getParts() { return parts; }

    public void setHumEnabled(boolean enabled) {
        if (hum == null) return;
        if (enabled) hum.resume(); else hum.pause();
    }

    public void cleanUp() {
        if (hum != null) hum.delete();
    }
}
