package entities;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.util.vector.Vector3f;

// Proyecto final: cámara orbital (como en los programas de astronomía).
// Gira alrededor de un objetivo (el Sol, un planeta, una nave...) y lo sigue mientras se mueve.
//   Ratón: arrastrar con clic izquierdo = girar, rueda = acercar/alejar
//   Teclado: A/D o flechas izq/der = girar, W/S o flechas arriba/abajo = inclinar, Q/E = acercar/alejar
// Hereda de Camera para que Maths.createViewMatrix y los shaders la usen sin cambios.
public class OrbitCamera extends Camera {

    private static final float MIN_PITCH = -85, MAX_PITCH = 85;

    private Entity target;                 // null = el origen (el Sol)
    private Vector3f focusOffset = new Vector3f(); // se reduce a 0 -> transición suave al cambiar de objetivo
    private float distance, targetDistance;
    private float yaw, pitch;
    private float autoRotate = 0.02f;      // giro lento automático (modo "presentación")

    private Vector3f position = new Vector3f();

    public OrbitCamera(float distance, float pitch, float yaw) {
        this.distance = this.targetDistance = distance;
        this.pitch = pitch;
        this.yaw = yaw;
        updatePosition();
    }

    // Cambia de objetivo sin brincos: la cámara "viaja" del punto anterior al nuevo
    public void setTarget(Entity newTarget, float newDistance) {
        Vector3f oldFocus = getFocus();
        target = newTarget;
        Vector3f t = targetPosition();
        focusOffset = new Vector3f(oldFocus.x - t.x, oldFocus.y - t.y, oldFocus.z - t.z);
        targetDistance = newDistance;
    }

    @Override
    public void move() {
        // Ratón
        int wheel = Mouse.getDWheel();
        if (wheel != 0) targetDistance *= (wheel > 0) ? 0.88f : 1.13f;
        int dx = Mouse.getDX(), dy = Mouse.getDY();
        if (Mouse.isButtonDown(0)) {
            yaw += dx * 0.3f;
            pitch -= dy * 0.3f;
            autoRotate = 0;                // el usuario tomó el control
        }
        // Teclado
        if (Keyboard.isKeyDown(Keyboard.KEY_A) || Keyboard.isKeyDown(Keyboard.KEY_LEFT)) { yaw -= 1.0f; autoRotate = 0; }
        if (Keyboard.isKeyDown(Keyboard.KEY_D) || Keyboard.isKeyDown(Keyboard.KEY_RIGHT)) { yaw += 1.0f; autoRotate = 0; }
        if (Keyboard.isKeyDown(Keyboard.KEY_W) || Keyboard.isKeyDown(Keyboard.KEY_UP)) pitch += 0.8f;
        if (Keyboard.isKeyDown(Keyboard.KEY_S) || Keyboard.isKeyDown(Keyboard.KEY_DOWN)) pitch -= 0.8f;
        if (Keyboard.isKeyDown(Keyboard.KEY_Q)) targetDistance *= 0.98f;
        if (Keyboard.isKeyDown(Keyboard.KEY_E)) targetDistance *= 1.02f;

        targetDistance = Math.max(1.2f, Math.min(320f, targetDistance));
        pitch = Math.max(MIN_PITCH, Math.min(MAX_PITCH, pitch));
        yaw += autoRotate;

        // Suavizado: la distancia y el foco se acercan poco a poco a su valor deseado
        distance += (targetDistance - distance) * 0.08f;
        focusOffset.scale(0.93f);
        updatePosition();
    }

    public void toggleAutoRotate() {
        autoRotate = (autoRotate == 0) ? 0.02f : 0;
    }

    private Vector3f targetPosition() {
        return target == null ? new Vector3f(0, 0, 0) : target.getPosition();
    }

    public Vector3f getFocus() {
        Vector3f t = targetPosition();
        return new Vector3f(t.x + focusOffset.x, t.y + focusOffset.y, t.z + focusOffset.z);
    }

    // Coordenadas esféricas alrededor del foco. Con pitch > 0 la cámara está arriba mirando hacia abajo.
    private void updatePosition() {
        Vector3f f = getFocus();
        double p = Math.toRadians(pitch), y = Math.toRadians(yaw);
        position.x = f.x - (float) (distance * Math.cos(p) * Math.sin(y));
        position.y = f.y + (float) (distance * Math.sin(p));
        position.z = f.z + (float) (distance * Math.cos(p) * Math.cos(y));
    }

    // Hacia dónde mira la cámara (para orientar al "oyente" del audio)
    public Vector3f getForward() {
        double p = Math.toRadians(pitch), y = Math.toRadians(yaw);
        return new Vector3f((float) (Math.cos(p) * Math.sin(y)), (float) -Math.sin(p), (float) (-Math.cos(p) * Math.cos(y)));
    }

    @Override public Vector3f getPosition() { return position; }
    @Override public float getPitch() { return pitch; }
    @Override public float getYaw() { return yaw; }
    @Override public float getRoll() { return 0; }
}
