package audio;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.util.WaveData;
import org.lwjgl.util.vector.Vector3f;

// Proyecto final: audio con OpenAL (ya viene dentro de lwjgl.jar y los DLL OpenAL32/OpenAL64 de lib/natives)
// Se encarga de iniciar OpenAL, cargar archivos .wav a buffers y mover al "oyente" junto con la cámara.
public class AudioMaster {

    private static List<Integer> buffers = new ArrayList<Integer>();
    private static boolean available = false;

    public static void init() {
        try {
            AL.create();
            // El volumen baja con la distancia (para el zumbido 3D de las naves)
            AL10.alDistanceModel(AL10.AL_INVERSE_DISTANCE_CLAMPED);
            available = true;
        } catch (LWJGLException e) {
            System.err.println("No se pudo iniciar OpenAL, se continúa sin sonido.");
            e.printStackTrace();
        }
    }

    public static boolean isAvailable() {
        return available;
    }

    // Carga res/<nombre>.wav (PCM 16 bits). Para sonido 3D el archivo debe ser MONO.
    public static int loadSound(String fileName) {
        if (!available) return -1;
        int buffer = AL10.alGenBuffers();
        buffers.add(buffer);
        try {
            WaveData waveFile = WaveData.create(new BufferedInputStream(new FileInputStream("res/" + fileName + ".wav")));
            AL10.alBufferData(buffer, waveFile.format, waveFile.data, waveFile.samplerate);
            waveFile.dispose();
        } catch (FileNotFoundException e) {
            System.err.println("No se encontró res/" + fileName + ".wav");
        }
        return buffer;
    }

    // El oyente es la cámara: posición + hacia dónde mira, para que el sonido salga del lado correcto
    public static void setListener(Vector3f position, Vector3f forward) {
        if (!available) return;
        AL10.alListener3f(AL10.AL_POSITION, position.x, position.y, position.z);
        FloatBuffer orientation = BufferUtils.createFloatBuffer(6);
        orientation.put(new float[] { forward.x, forward.y, forward.z, 0, 1, 0 });
        orientation.flip();
        AL10.alListener(AL10.AL_ORIENTATION, orientation);
    }

    public static void cleanUp() {
        if (!available) return;
        for (int buffer : buffers) {
            AL10.alDeleteBuffers(buffer);
        }
        AL.destroy();
    }
}
