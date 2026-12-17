package engineTester;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import org.lwjgl.util.vector.Vector3f;

import audio.AudioMaster;
import audio.Source;
import entities.Asteroid;
import entities.Comet;
import entities.Entity;
import entities.Light;
import entities.OrbitCamera;
import entities.Planet;
import entities.Spaceship;
import models.AsteroidGenerator;
import models.LatheGenerator;
import models.RawModel;
import models.RingGenerator;
import models.StarfieldGenerator;
import models.TexturedModel;
import renderEngine.DisplayManager;
import renderEngine.Loader;
import renderEngine.MasterRenderer;
import renderEngine.OBJLoader;
import textures.ModelTexture;
import toolbox.Maths;

//  Sistema Solar - Proyecto final de Graficación 3D
//
//  Controles:
//    Ratón (arrastrar) / A D W S / flechas : girar la cámara     Rueda / Q E : acercar y alejar
//    0 = Sol (vista general)   1..8 = Mercurio..Neptuno   9 / N = seguir a las naves   C = seguir un cometa
//    + / - = velocidad del tiempo    P = pausa    O = mostrar/ocultar órbitas
//    M = música encendida/apagada    R = giro automático de la cámara    ESC = salir
public class MainGameLoop {

    private static final String[] NAMES = { "Mercurio", "Venus", "Tierra", "Marte", "Júpiter", "Saturno", "Urano", "Neptuno" };
    private static final float[] SPEEDS = { 0.25f, 0.5f, 1f, 2f, 4f, 8f };

    public static void main(String[] args) {

        DisplayManager.createDisplay();
        Loader loader = new Loader();
        AudioMaster.init();
        Random random = new Random(2026);

        // ================= AUDIO =================
        int musicBuffer = AudioMaster.loadSound("musica_espacial");
        int humBuffer = AudioMaster.loadSound("zumbido_ovni");
        Source music = new Source(false);
        music.setLooping(true);
        music.setVolume(0.6f);
        music.play(musicBuffer);

        // ================= FONDO: NEBULOSA + ESTRELLAS =================
        RawModel sphere = OBJLoader.loadObjModel("planeta", loader);
        // Ambos siguen a la cámara, así que nunca se alcanzan (efecto de "infinito").
        // Se inclinan 60° para que la Vía Láctea cruce el cielo en diagonal.
        Entity nebula = new Entity(glow(sphere, loader, "nebulosa"), new Vector3f(), 60, 0, 0, 470);
        Entity stars = new Entity(glow(StarfieldGenerator.generate(loader, 6000, 420, 7), loader, "estrellas"),
                new Vector3f(), 60, 0, 0, 1);

        // ================= SOL =================
        TexturedModel solModel = texturedModel(sphere, loader, "sol");
        solModel.getTexture().setEmissive(true);           // brilla con luz propia
        Planet sol = new Planet(solModel, 6f, 0, 0, 0.05f, 0, 0, null);
        Light luz = new Light(new Vector3f(0, 0, 0), new Vector3f(1f, 0.97f, 0.9f));
        RawModel disk = LatheGenerator.generateDisk(loader, 64);
        Entity corona = new Entity(glow(disk, loader, "resplandor_sol"), new Vector3f(), 0, 0, 0, 13);
        Entity halo = new Entity(glow(disk, loader, "halo_sol"), new Vector3f(), 0, 0, 0, 42);

        // ================= PLANETAS =================
        // Planet(modelo, radio, radioÓrbita, velÓrbita, velGiro, inclinaciónEje, ánguloInicial, centro)
        List<Planet> planetas = new ArrayList<Planet>();
        Planet mercurio = new Planet(texturedModel(sphere, loader, "mercurio"), 0.5f, 10, 0.60f, 0.2f, 0, 30, null);
        Planet venus    = new Planet(texturedModel(sphere, loader, "venus"),    0.9f, 14, 0.40f, 0.1f, 177, 120, null);
        Planet tierra   = new Planet(texturedModel(sphere, loader, "tierra"),   1.0f, 19, 0.25f, 1.0f, 23.4f, 210, null);
        Planet marte    = new Planet(texturedModel(sphere, loader, "marte"),    0.7f, 24, 0.20f, 1.0f, 25, 300, null);
        Planet jupiter  = new Planet(texturedModel(sphere, loader, "jupiter"),  2.8f, 36, 0.11f, 2.0f, 3, 60, null);
        Planet saturno  = new Planet(texturedModel(sphere, loader, "saturno"),  2.4f, 47, 0.08f, 1.8f, 26.7f, 160, null);
        Planet urano    = new Planet(texturedModel(sphere, loader, "urano"),    1.6f, 58, 0.06f, 1.2f, 97.8f, 250, null);
        Planet neptuno  = new Planet(texturedModel(sphere, loader, "neptuno"),  1.5f, 67, 0.045f, 1.3f, 28, 340, null);
        planetas.add(mercurio); planetas.add(venus); planetas.add(tierra); planetas.add(marte);
        planetas.add(jupiter); planetas.add(saturno); planetas.add(urano); planetas.add(neptuno);
        tierra.getModel().getTexture().setReflectivity(0.35f);   // reflejo del Sol en los océanos
        tierra.getModel().getTexture().setShineDamper(12);

        Planet luna = new Planet(texturedModel(sphere, loader, "mercurio"), 0.27f, 2.2f, 1.5f, 0.3f, 0, 0, tierra);

        TexturedModel anilloModel = new TexturedModel(RingGenerator.generateRing(loader, 1.3f, 2.3f, 128),
                new ModelTexture(loader.loadTexture("anillo")));
        Entity anillo = new Entity(anilloModel, new Vector3f(0, 0, 0), 26.7f, 0, 0, 2.4f);

        // Atmósferas: disco con un aro brillante que siempre mira a la cámara
        List<Entity> atmosferas = new ArrayList<Entity>();
        List<Planet> conAtmosfera = new ArrayList<Planet>();
        addAtmosphere(venus, glow(disk, loader, "atmosfera_amarilla"), atmosferas, conAtmosfera);
        addAtmosphere(tierra, glow(disk, loader, "atmosfera_azul"), atmosferas, conAtmosfera);
        TexturedModel atmCian = glow(disk, loader, "atmosfera_cian");
        addAtmosphere(urano, atmCian, atmosferas, conAtmosfera);
        addAtmosphere(neptuno, atmCian, atmosferas, conAtmosfera);

        // Líneas de órbita (anillos muy delgados con brillo aditivo)
        List<Entity> orbitas = new ArrayList<Entity>();
        ModelTexture orbitTexture = new ModelTexture(loader.loadTexture("orbita"));
        orbitTexture.setGlow(true);
        for (Planet p : planetas) {
            float r = p.getOrbitRadius();
            float w = 0.04f + r * 0.0015f;
            orbitas.add(new Entity(new TexturedModel(RingGenerator.generateRing(loader, r - w, r + w, 256), orbitTexture),
                    new Vector3f(0, 0, 0), 0, 0, 0, 1));
        }

        // ================= CINTURÓN DE ASTEROIDES (entre Marte y Júpiter) =================
        TexturedModel[] rocas = new TexturedModel[4];
        int rocaTexture = loader.loadTexture("asteroide");
        for (int i = 0; i < rocas.length; i++) {
            rocas[i] = new TexturedModel(AsteroidGenerator.generate(loader, 100 + i), new ModelTexture(rocaTexture));
        }
        List<Asteroid> asteroides = new ArrayList<Asteroid>();
        for (int i = 0; i < 1100; i++) {
            asteroides.add(new Asteroid(rocas[i % rocas.length], random, 27f, 32.5f));
        }

        // ================= COMETAS =================
        TexturedModel nucleo = new TexturedModel(AsteroidGenerator.generate(loader, 999),
                new ModelTexture(loader.loadTexture("hielo")));
        TexturedModel coma = glow(disk, loader, "coma");
        TexturedModel colaIonica = glow(LatheGenerator.generate(loader,
                new float[] { 0f, 0.06f, 0.12f, 0.16f }, new float[] { 0f, 0.15f, 0.5f, 1f }, 24), loader, "cola_ionica");
        TexturedModel colaPolvo = glow(LatheGenerator.generate(loader,
                new float[] { 0f, 0.1f, 0.22f, 0.32f }, new float[] { 0f, 0.2f, 0.6f, 1f }, 24), loader, "cola_polvo");
        List<Comet> cometas = new ArrayList<Comet>();
        cometas.add(new Comet(nucleo, coma, colaIonica, colaPolvo, 62, 0.85f, 18, 40, 270));
        cometas.add(new Comet(nucleo, coma, colaIonica, colaPolvo, 48, 0.78f, -25, 160, 100));

        // ================= NAVES CON ALIENS =================
        Spaceship.Models naveModels = new Spaceship.Models();
        naveModels.hull = new TexturedModel(LatheGenerator.generate(loader,
                new float[] { 0f, 0.35f, 0.75f, 0.95f, 1.0f, 0.95f, 0.75f, 0.45f, 0.2f, 0f },
                new float[] { -0.28f, -0.27f, -0.17f, -0.07f, 0f, 0.06f, 0.13f, 0.19f, 0.215f, 0.22f }, 48),
                new ModelTexture(loader.loadTexture("ovni_casco")));
        naveModels.hull.getTexture().setReflectivity(0.8f);       // metal brillante
        naveModels.hull.getTexture().setShineDamper(18);
        float[] domeR = new float[9], domeY = new float[9];
        for (int i = 0; i < 9; i++) {                              // media esfera de radio 1
            double a = Math.PI / 2 * i / 8;
            domeR[i] = (float) Math.cos(a);
            domeY[i] = (float) Math.sin(a);
        }
        naveModels.dome = glow(LatheGenerator.generate(loader, domeR, domeY, 32), loader, "ovni_cupula");
        naveModels.alien = texturedModel(sphere, loader, "alien");
        naveModels.eye = texturedModel(sphere, loader, "ojo_alien");
        naveModels.eye.getTexture().setReflectivity(1f);
        naveModels.eye.getTexture().setShineDamper(30);
        naveModels.lightOn = texturedModel(sphere, loader, "luz_ovni_on");
        naveModels.lightOn.getTexture().setEmissive(true);
        naveModels.lightOff = texturedModel(sphere, loader, "luz_ovni_off");
        naveModels.lightOff.getTexture().setEmissive(true);
        naveModels.beam = glow(LatheGenerator.generate(loader,
                new float[] { 0.12f, 0.35f, 0.55f }, new float[] { 0f, 0.5f, 1f }, 24), loader, "haz");

        List<Spaceship> naves = new ArrayList<Spaceship>();
        naves.add(new Spaceship(naveModels, tierra, 0.6f, 1.9f, 1.2f, 0.35f, 0, true, new Source(true), humBuffer));
        naves.add(new Spaceship(naveModels, null, 42f, 6f, 0.12f, 0.6f, 40, false, new Source(true), humBuffer));
        naves.add(new Spaceship(naveModels, jupiter, 5.5f, 1.5f, -0.8f, 0.5f, 90, false, new Source(true), humBuffer));
        naves.add(new Spaceship(naveModels, saturno, 6.5f, -1.2f, 0.6f, 0.45f, 200, false, new Source(true), humBuffer));

        // ================= CÁMARA Y RENDER =================
        OrbitCamera camera = new OrbitCamera(150, 28, 0);
        MasterRenderer renderer = new MasterRenderer();

        int speedIndex = 2;
        boolean paused = false, showOrbits = true, musicOn = true;
        int shipIndex = 0, cometIndex = 0;
        String focusName = "Sistema Solar";
        updateTitle(focusName, SPEEDS[speedIndex], paused);
        printControls();

        while (!Display.isCloseRequested()) {

            // ---------- Teclado: eventos de una sola pulsación ----------
            while (Keyboard.next()) {
                if (!Keyboard.getEventKeyState()) continue;
                int key = Keyboard.getEventKey();
                if (key == Keyboard.KEY_ESCAPE) {
                    cleanUp(renderer, loader, music, naves);
                    return;
                } else if (key == Keyboard.KEY_0) {
                    camera.setTarget(null, 150); focusName = "Sistema Solar";
                } else if (key >= Keyboard.KEY_1 && key <= Keyboard.KEY_8) {
                    int i = key - Keyboard.KEY_1;
                    Planet p = planetas.get(i);
                    camera.setTarget(p, p.getScale() * 7 + 3); focusName = NAMES[i];
                } else if (key == Keyboard.KEY_9 || key == Keyboard.KEY_N) {
                    Spaceship s = naves.get(shipIndex);
                    camera.setTarget(s.getHull(), 4); focusName = "Nave alien " + (shipIndex + 1);
                    shipIndex = (shipIndex + 1) % naves.size();
                } else if (key == Keyboard.KEY_C) {
                    camera.setTarget(cometas.get(cometIndex), 14); focusName = "Cometa " + (cometIndex + 1);
                    cometIndex = (cometIndex + 1) % cometas.size();
                } else if (key == Keyboard.KEY_ADD || key == Keyboard.KEY_EQUALS) {
                    speedIndex = Math.min(SPEEDS.length - 1, speedIndex + 1);
                } else if (key == Keyboard.KEY_SUBTRACT || key == Keyboard.KEY_MINUS) {
                    speedIndex = Math.max(0, speedIndex - 1);
                } else if (key == Keyboard.KEY_P) {
                    paused = !paused;
                } else if (key == Keyboard.KEY_O) {
                    showOrbits = !showOrbits;
                } else if (key == Keyboard.KEY_R) {
                    camera.toggleAutoRotate();
                } else if (key == Keyboard.KEY_M) {
                    musicOn = !musicOn;
                    if (musicOn) music.resume(); else music.pause();
                    for (Spaceship s : naves) s.setHumEnabled(musicOn);
                }
                updateTitle(focusName, SPEEDS[speedIndex], paused);
            }
            float dt = paused ? 0 : SPEEDS[speedIndex];

            // ---------- Actualizar el mundo ----------
            sol.update(dt);
            for (Planet p : planetas) p.update(dt);
            luna.update(dt);
            anillo.setPosition(new Vector3f(saturno.getPosition()));
            for (Asteroid a : asteroides) a.update(dt);
            for (Spaceship s : naves) s.update(dt);
            camera.move();
            Vector3f camPos = camera.getPosition();
            for (Comet c : cometas) c.update(dt, camPos);

            // fondo pegado a la cámara
            nebula.setPosition(new Vector3f(camPos));
            stars.setPosition(new Vector3f(camPos));
            // resplandores y atmósferas siempre de frente a la cámara
            faceCamera(corona, sol.getPosition(), camPos);
            faceCamera(halo, sol.getPosition(), camPos);
            for (int i = 0; i < atmosferas.size(); i++) {
                Planet p = conAtmosfera.get(i);
                Entity atm = atmosferas.get(i);
                atm.setPosition(new Vector3f(p.getPosition()));
                faceCamera(atm, p.getPosition(), camPos);
            }
            AudioMaster.setListener(camPos, camera.getForward());

            // ---------- Mandar todo a dibujar ----------
            renderer.processEntity(nebula);
            renderer.processEntity(stars);
            renderer.processEntity(sol);
            renderer.processEntity(corona);
            renderer.processEntity(halo);
            for (Planet p : planetas) renderer.processEntity(p);
            renderer.processEntity(luna);
            renderer.processEntity(anillo);
            for (Entity e : atmosferas) renderer.processEntity(e);
            if (showOrbits) for (Entity e : orbitas) renderer.processEntity(e);
            for (Asteroid a : asteroides) renderer.processEntity(a);
            for (Comet c : cometas) for (Entity e : c.getParts()) renderer.processEntity(e);
            for (Spaceship s : naves) for (Entity e : s.getParts()) renderer.processEntity(e);
            renderer.render(luz, camera);

            DisplayManager.updateDisplay();
        }

        cleanUp(renderer, loader, music, naves);
    }

    private static void cleanUp(MasterRenderer renderer, Loader loader, Source music, List<Spaceship> naves) {
        music.delete();
        for (Spaceship s : naves) s.cleanUp();
        AudioMaster.cleanUp();
        renderer.cleanUp();
        loader.cleanUp();
        DisplayManager.closeDisplay();
    }

    private static TexturedModel texturedModel(RawModel model, Loader loader, String textureName) {
        return new TexturedModel(model, new ModelTexture(loader.loadTexture(textureName)));
    }

    // Modelo con brillo aditivo (no se ilumina, suma su luz a lo de atrás)
    private static TexturedModel glow(RawModel model, Loader loader, String textureName) {
        TexturedModel m = texturedModel(model, loader, textureName);
        m.getTexture().setGlow(true);
        return m;
    }

    private static void addAtmosphere(Planet planet, TexturedModel model, List<Entity> list, List<Planet> owners) {
        list.add(new Entity(model, new Vector3f(), 0, 0, 0, planet.getScale() * 1.18f));
        owners.add(planet);
    }

    private static void faceCamera(Entity e, Vector3f center, Vector3f camPos) {
        e.setPosition(new Vector3f(center));
        Maths.pointYAxis(e, Vector3f.sub(camPos, center, null));
    }

    private static void updateTitle(String focus, float speed, boolean paused) {
        Display.setTitle("Sistema Solar  |  " + focus + "  |  velocidad x" + speed + (paused ? "  (PAUSA)" : ""));
    }

    private static void printControls() {
        System.out.println("=========== SISTEMA SOLAR - CONTROLES ===========");
        System.out.println(" Arrastrar ratón / A D W S / flechas : girar cámara");
        System.out.println(" Rueda del ratón / Q E                : acercar / alejar");
        System.out.println(" 0 = Sol   1..8 = planetas   9 / N = naves   C = cometas");
        System.out.println(" + / - = velocidad   P = pausa   O = órbitas   M = música   R = giro automático");
        System.out.println(" ESC = salir");
        System.out.println("=================================================");
    }
}
