package toolbox;

import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import entities.Camera;

public class Maths {

    // Clase 6: matriz de transformación (traslación, rotación en X/Y/Z y escala)
    public static Matrix4f createTransformationMatrix(Vector3f translation, float rx, float ry,
            float rz, float scale) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();
        Matrix4f.translate(translation, matrix, matrix);
        Matrix4f.rotate((float) Math.toRadians(rx), new Vector3f(1, 0, 0), matrix, matrix);
        Matrix4f.rotate((float) Math.toRadians(ry), new Vector3f(0, 1, 0), matrix, matrix);
        Matrix4f.rotate((float) Math.toRadians(rz), new Vector3f(0, 0, 1), matrix, matrix);
        Matrix4f.scale(new Vector3f(scale, scale, scale), matrix, matrix);
        return matrix;
    }

    // Clase 8: matriz de vista (el mundo se mueve al revés que la cámara)
    public static Matrix4f createViewMatrix(Camera camera) {
        Matrix4f viewMatrix = new Matrix4f();
        viewMatrix.setIdentity();
        Matrix4f.rotate((float) Math.toRadians(camera.getPitch()), new Vector3f(1, 0, 0), viewMatrix, viewMatrix);
        Matrix4f.rotate((float) Math.toRadians(camera.getYaw()), new Vector3f(0, 1, 0), viewMatrix, viewMatrix);
        Matrix4f.rotate((float) Math.toRadians(camera.getRoll()), new Vector3f(0, 0, 1), viewMatrix, viewMatrix);
        Vector3f cameraPos = camera.getPosition();
        Vector3f negativeCameraPos = new Vector3f(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        Matrix4f.translate(negativeCameraPos, viewMatrix, viewMatrix);
        return viewMatrix;
    }

    // Proyecto final: gira una entidad para que su eje +Y apunte en la dirección "dir".
    // Con el orden de rotaciones de createTransformationMatrix (X, luego Y, luego Z) y rotY = 0:
    //   eje Y -> (-sin rz, cos rz * cos rx, cos rz * sin rx)
    // Sirve para orientar colas de cometa, el haz del OVNI y discos que miran a la cámara.
    public static void pointYAxis(entities.Entity entity, Vector3f dir) {
        float len = dir.length();
        if (len < 1e-6f) return;
        float x = dir.x / len, y = dir.y / len, z = dir.z / len;
        float c = (float) Math.sqrt(y * y + z * z);
        entity.setRotZ((float) Math.toDegrees(Math.atan2(-x, c)));
        entity.setRotX((float) Math.toDegrees(Math.atan2(z, y)));
        entity.setRotY(0);
    }
}
