package entities;

import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Vector3f;

// Clase 8 (ampliada para el proyecto final): cámara controlada con el teclado
public class Camera {

    private static final float SPEED = 0.4f;      // unidades por cuadro
    private static final float TURN_SPEED = 0.4f; // grados por cuadro

    private Vector3f position = new Vector3f(0, 0, 0);
    private float pitch; // rotación en X (arriba/abajo)
    private float yaw;   // rotación en Y (izquierda/derecha)
    private float roll;  // rotación en Z (inclinación)

    public Camera() {
    }

    public Camera(Vector3f position, float pitch) {
        this.position = position;
        this.pitch = pitch;
    }

    public void move() {
        // W/S: adelante/atrás   A/D: izquierda/derecha   Espacio/Shift: subir/bajar
        if (Keyboard.isKeyDown(Keyboard.KEY_W)) position.z -= SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_S)) position.z += SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_A)) position.x -= SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_D)) position.x += SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_SPACE)) position.y += SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) position.y -= SPEED;
        // flechas arriba/abajo: inclinar la vista
        if (Keyboard.isKeyDown(Keyboard.KEY_UP)) pitch -= TURN_SPEED;
        if (Keyboard.isKeyDown(Keyboard.KEY_DOWN)) pitch += TURN_SPEED;
    }

    public Vector3f getPosition() { return position; }
    public float getPitch() { return pitch; }
    public float getYaw() { return yaw; }
    public float getRoll() { return roll; }
}
