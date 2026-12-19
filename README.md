# Sistema Solar en 3D con OpenGL

Simulación interactiva del Sistema Solar en Java con LWJGL 2 y OpenGL 3.2: el Sol, los ocho planetas, la Luna, el anillo de Saturno, 1 100 asteroides, dos cometas, cuatro naves con audio 3D y una cámara orbital que sigue a cualquiera de ellos.

Proyecto final de Graficación 3D, Ingeniería Mecatrónica, IPN UPIIH. Proyecto individual, hecho sobre el motor gráfico *GameEngine* que armamos en clase (ver [Qué es del motor de clase](#qué-es-del-motor-de-clase-y-qué-es-del-proyecto)).

<p align="center">
  <img src="docs/capturas/vista_general.jpg" width="100%" alt="Vista general del Sistema Solar con órbitas, cinturón de asteroides y fondo de estrellas"/>
</p>

## Requisitos

- JDK 17 o más nuevo (yo lo compilé con Java 25)
- Tarjeta de video con OpenGL 3.2
- [LWJGL 2.9.3](https://legacy.lwjgl.org/) (`lwjgl.jar`, `lwjgl_util.jar` y las bibliotecas nativas de tu sistema)
- [Slick-Util](https://slick.ninjacave.com/slick-util/) (`slick-util.jar`), para cargar las texturas PNG
- Opcional: Eclipse, porque el repo trae el `.project` y el `.classpath`

Las bibliotecas no vienen en el repo (`lib/` está en el `.gitignore`).

## Cómo correrlo

1. Clona el repo y crea esta carpeta con las bibliotecas:
   ```
   lib/jars/lwjgl.jar
   lib/jars/lwjgl_util.jar
   lib/jars/slick-util.jar
   lib/natives/            (los .dll, .so o .dylib de LWJGL para tu sistema)
   ```
2. **En Eclipse:** *File → Import → Existing Projects into Workspace*, elige la carpeta y ejecuta `engineTester.MainGameLoop`. El `.classpath` ya apunta a `lib/`.
3. **Sin Eclipse**, desde la carpeta del proyecto (PowerShell en Windows):
   ```
   javac -cp "lib/jars/*" -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
   java -Djava.library.path=lib/natives -cp "bin;lib/jars/*" engineTester.MainGameLoop
   ```
   En Linux o macOS el separador del classpath es `:` en lugar de `;`.

El directorio de trabajo tiene que ser la carpeta del proyecto: las texturas se leen de `res/` y los shaders de `src/shaders/`.

**Audio (opcional):** los sonidos no vienen en el repo. Pon dos WAV propios en `res/`, `musica_espacial.wav` y `zumbido_ovni.wav` (mono, para que el sonido sea posicional). Sin ellos corre igual, en silencio, y avisa en la consola.

## Controles

| Tecla | Acción |
|---|---|
| Arrastrar con el ratón, `A` `D` `W` `S` o flechas | Girar la cámara |
| Rueda del ratón, `Q` `E` | Acercar y alejar |
| `0` | Volver al Sol (vista general) |
| `1` a `8` | Seguir a Mercurio … Neptuno |
| `9` o `N` | Seguir a las naves |
| `C` | Seguir a un cometa |
| `+` `-` | Velocidad del tiempo |
| `P` | Pausa |
| `O` | Mostrar u ocultar las órbitas |
| `M` | Música y sonidos |
| `R` | Giro automático de la cámara |
| `Esc` | Salir |

## Qué hay en la escena y dónde está

| Elemento | Clase | Detalle |
|---|---|---|
| Planetas y Luna | `entities/Planet` | Traslación, rotación e inclinación del eje; la Luna orbita a la Tierra |
| Anillo de Saturno | `models/RingGenerator` | Malla generada por código |
| Asteroides | `entities/Asteroid`, `models/AsteroidGenerator` | Icosaedros deformados; velocidad por la 3.ª ley de Kepler, ω ∝ r<sup>−3/2</sup> |
| Cometas | `entities/Comet` | Órbita elíptica con dθ/dt = h / r² (2.ª ley de Kepler) y dos colas en contra del Sol |
| Naves | `entities/Spaceship`, `models/LatheGenerator` | Piezas de revolución, luces y haz |
| Estrellas | `models/StarfieldGenerator` | 6 000 estrellas en una sola malla |
| Cámara | `entities/OrbitCamera` | Órbita alrededor del objetivo con transiciones suaves |
| Audio | `audio/AudioMaster`, `audio/Source` | OpenAL; el oyente se mueve con la cámara |
| Iluminación | `shaders/fragmentShader.txt` | Phong con una luz puntual; `emissive` para el Sol y `glow` para la pasada aditiva |

## Qué es del motor de clase y qué es del proyecto

El motor *GameEngine* se construyó clase por clase durante el curso, siguiendo la estructura del tutorial *OpenGL 3D Game Tutorial* de ThinMatrix. Encima de eso hice el Sistema Solar:

| Parte | Origen |
|---|---|
| `DisplayManager`, `Loader`, `OBJLoader`, `ShaderProgram`, `EntityRenderer`, `Terrain*` | Motor de clase (algunas ampliadas, por ejemplo el antialiasing 4×) |
| `MasterRenderer`, `Maths`, `StaticShader` y los shaders | Motor de clase, ampliados con la pasada aditiva, `emissive`, `glow` y la orientación hacia la cámara |
| `Planet`, `Asteroid`, `Comet`, `Spaceship`, `OrbitCamera` | Proyecto final |
| `RingGenerator`, `LatheGenerator`, `AsteroidGenerator`, `StarfieldGenerator` | Proyecto final |
| `AudioMaster`, `Source` y `MainGameLoop` | Proyecto final |

En el código, los comentarios `// Clase N` y `// Proyecto final` marcan de dónde viene cada parte. Las texturas de los planetas son recursos de uso libre con fines educativos.

## Si algo no funciona

- **`UnsatisfiedLinkError: no lwjgl in java.library.path`:** faltan las nativas en `lib/natives` o no se pasó `-Djava.library.path`.
- **`FileNotFoundException: res/...` o error al leer un shader:** el programa no se corrió desde la carpeta del proyecto.
- **Error al crear el contexto de OpenGL:** la tarjeta o el controlador no soportan OpenGL 3.2.

## Estructura

```
src/
  engineTester/   MainGameLoop: arma la escena y corre el ciclo principal
  entities/       Planet, Asteroid, Comet, Spaceship, OrbitCamera, Light…
  models/         generadores de mallas y modelos con textura
  renderEngine/   ventana, carga de VAO/VBO y texturas, renderizadores
  shaders/        shaders GLSL (vertex y fragment) y sus clases
  audio/          música y sonido 3D con OpenAL
  toolbox/        matrices de transformación y de vista
res/              texturas PNG y planeta.obj
docs/             reporte técnico y capturas
```

## Documentación

El [reporte técnico](docs/reporte_sistema_solar.pdf) explica el diseño, las bases matemáticas (transformaciones homogéneas, proyección, Phong y las leyes de Kepler) y los resultados. Más capturas en `docs/capturas/`.
