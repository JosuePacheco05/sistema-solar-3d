package audio;

import org.lwjgl.openal.AL10;
import org.lwjgl.util.vector.Vector3f;

// Proyecto final: una fuente de sonido (como una bocina colocada en el mundo)
public class Source {

    private int sourceId = -1;

    // positional = false -> música "pegada" a la cámara (siempre se oye igual)
    // positional = true  -> sonido 3D que se oye más fuerte cerca y suena del lado correcto
    public Source(boolean positional) {
        if (!AudioMaster.isAvailable()) return;
        sourceId = AL10.alGenSources();
        if (positional) {
            AL10.alSourcef(sourceId, AL10.AL_REFERENCE_DISTANCE, 2f);
            AL10.alSourcef(sourceId, AL10.AL_ROLLOFF_FACTOR, 1.5f);
            AL10.alSourcef(sourceId, AL10.AL_MAX_DISTANCE, 60f);
        } else {
            AL10.alSourcei(sourceId, AL10.AL_SOURCE_RELATIVE, AL10.AL_TRUE);
            AL10.alSource3f(sourceId, AL10.AL_POSITION, 0, 0, 0);
        }
    }

    public void play(int buffer) {
        if (sourceId < 0 || buffer < 0) return;
        AL10.alSourceStop(sourceId);
        AL10.alSourcei(sourceId, AL10.AL_BUFFER, buffer);
        AL10.alSourcePlay(sourceId);
    }

    public void pause() {
        if (sourceId >= 0) AL10.alSourcePause(sourceId);
    }

    public void resume() {
        if (sourceId >= 0) AL10.alSourcePlay(sourceId);
    }

    public boolean isPlaying() {
        return sourceId >= 0 && AL10.alGetSourcei(sourceId, AL10.AL_SOURCE_STATE) == AL10.AL_PLAYING;
    }

    public void setLooping(boolean loop) {
        if (sourceId >= 0) AL10.alSourcei(sourceId, AL10.AL_LOOPING, loop ? AL10.AL_TRUE : AL10.AL_FALSE);
    }

    public void setVolume(float volume) {
        if (sourceId >= 0) AL10.alSourcef(sourceId, AL10.AL_GAIN, volume);
    }

    public void setPitch(float pitch) {
        if (sourceId >= 0) AL10.alSourcef(sourceId, AL10.AL_PITCH, pitch);
    }

    public void setPosition(Vector3f p) {
        if (sourceId >= 0) AL10.alSource3f(sourceId, AL10.AL_POSITION, p.x, p.y, p.z);
    }

    public void delete() {
        if (sourceId < 0) return;
        AL10.alSourceStop(sourceId);
        AL10.alDeleteSources(sourceId);
    }
}
