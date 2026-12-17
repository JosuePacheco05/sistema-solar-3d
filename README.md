# Sistema Solar en 3D con OpenGL

Simulación interactiva del Sistema Solar hecha en **Java** con **LWJGL 2** y el *pipeline* programable de **OpenGL 3.2**. Es mi proyecto final de la materia Graficación 3D (Ingeniería Mecatrónica, UPIIH, IPN), construido sobre el motor gráfico que desarrollamos en clase.

<p align="center">
  <img src="docs/capturas/vista_general.jpg" width="100%" alt="Vista general del Sistema Solar con órbitas, cinturón de asteroides y fondo de estrellas"/>
</p>

## Qué tiene la escena

- **El Sol** en el origen como única fuente de luz puntual. Se dibuja como objeto emisivo, con halo y resplandor que siempre miran a la cámara.
- **Los ocho planetas** con traslación, rotación propia e inclinación axial real. La Tierra tiene una Luna en órbita jerárquica y Saturno un anillo generado por código.
- **Un cinturón de 1 100 asteroides** cuyas velocidades siguen la tercera ley de Kepler.
- **Dos cometas** en órbitas elípticas que cumplen la segunda ley de Kepler, con colas de polvo e iónica que apuntan en contra del Sol.
- **Cuatro naves alienígenas** armadas con varias piezas, luces intermitentes y un haz.
- **Fondo** de 6 000 estrellas con la franja de la Vía Láctea y una esfera de nebulosa.
- **Cámara orbital** con transiciones suaves para seguir a cualquier planeta, a las naves o a un cometa.
- **Audio posicional 3D** con OpenAL: el zumbido de las naves baja con la distancia.

En total son cerca de **1 200 entidades** que se dibujan en dos pasadas (sólida y aditiva) con un solo par de *shaders*.

## Capturas

| | |
|---|---|
| ![El Sol con su halo](docs/capturas/sol.jpg) | ![La Tierra, la Luna y una nave](docs/capturas/tierra_luna_nave.jpg) |
| ![Saturno y su anillo](docs/capturas/saturno.jpg) | ![Júpiter](docs/capturas/jupiter.jpg) |
| ![Un cometa con sus dos colas](docs/capturas/cometa.jpg) | ![Una nave alienígena](docs/capturas/nave_alien.jpg) |
| ![Marte y el cinturón de asteroides](docs/capturas/marte_cinturon.jpg) | ![Vista cenital de las órbitas](docs/capturas/vista_cenital.jpg) |

## Cómo está hecho

**Iluminación.** El *fragment shader* implementa el modelo de Phong con una fuente puntual: componente difusa más reflejo especular controlado por `reflectivity` y `shineDamper`. Los objetos marcados como `emissive` (el Sol, las luces de las naves) devuelven el color de su textura sin sombreado, y los marcados como `glow` se suman en una segunda pasada con mezcla aditiva.

**Mallas generadas por código.** No todo viene de archivos `.obj`. El anillo de Saturno, los asteroides (icosaedros subdivididos y deformados, con normales por cara para que se vean facetados como roca), el casco de las naves y las colas de los cometas (superficies de revolución, como en un torno) y el campo de estrellas se generan en las clases `*Generator`.

**Órbitas con física real.**
- La velocidad angular de cada asteroide sale de la tercera ley de Kepler: ω ∝ r<sup>−3/2</sup>.
- Los cometas siguen una cónica, *r = a(1 − e²) / (1 + e·cos θ)*, y su anomalía verdadera avanza con *dθ/dt = h / r²* (conservación del momento angular). Por eso van más rápido cerca del Sol y más lento lejos de él, como dice la segunda ley de Kepler.

**Dibujado por lotes.** El `MasterRenderer` agrupa las entidades por modelo con textura, de modo que el VAO, la textura y los uniformes de material se cargan una sola vez por lote.

### Qué es del motor de clase y qué es del proyecto

El motor *GameEngine* se construyó clase por clase durante el curso, siguiendo la estructura del tutorial *OpenGL 3D Game Tutorial* de ThinMatrix. Sobre esa base hice el Sistema Solar.

| Parte | Origen |
|---|---|
| `DisplayManager`, `Loader`, `OBJLoader`, `ShaderProgram`, `EntityRenderer`, `Terrain*` | Motor de clase (algunas ampliadas, por ejemplo el antialiasing 4×) |
| `MasterRenderer`, `Maths`, `StaticShader` y los *shaders* | Motor de clase, ampliados con la pasada aditiva, `emissive`, `glow` y la orientación hacia la cámara |
| `Planet`, `Asteroid`, `Comet`, `Spaceship`, `OrbitCamera` | Proyecto final |
| `RingGenerator`, `LatheGenerator`, `AsteroidGenerator`, `StarfieldGenerator` | Proyecto final |
| `AudioMaster`, `Source` y `MainGameLoop` | Proyecto final |

Las texturas de los planetas provienen de recursos de uso libre para fines educativos; se incluyen solo para que el proyecto pueda ejecutarse.

## Controles

| Tecla | Acción |
|---|---|
| Arrastrar con el ratón, `A` `D` `W` `S` o flechas | Girar la cámara |
| Rueda del ratón, `Q` `E` | Acercar y alejar |
| `0` | Volver al Sol (vista general) |
| `1` a `8` | Seguir a Mercurio … Neptuno |
| `9` o `N` | Seguir a las naves |
| `C` | Seguir a un cometa |
| `+` `-` | Cambiar la velocidad del tiempo |
| `P` | Pausa |
| `O` | Mostrar u ocultar las órbitas |
| `M` | Música y sonidos |
| `R` | Giro automático de la cámara |
| `Esc` | Salir |

## Cómo ejecutarlo

Necesitas un JDK reciente (el proyecto se compiló con Java 25) y una tarjeta de video con OpenGL 3.2.

1. Descarga [LWJGL 2.9.3](https://legacy.lwjgl.org/) y [Slick-Util](https://slick.ninjacave.com/slick-util/).
2. Copia `lwjgl.jar`, `lwjgl_util.jar` y `slick-util.jar` a `lib/jars/`, y las bibliotecas nativas de tu sistema a `lib/natives/`.
3. En Eclipse: *File → Import → Existing Projects into Workspace* y elige esta carpeta. El `.classpath` ya apunta a `lib/`.
4. Ejecuta `engineTester.MainGameLoop` con la carpeta del proyecto como directorio de trabajo, porque las texturas se leen de `res/`.

**Audio.** Los archivos de sonido no vienen en el repositorio. Para escuchar música y el zumbido de las naves, coloca dos archivos WAV propios en `res/` con los nombres `musica_espacial.wav` y `zumbido_ovni.wav` (mono para que el sonido sea posicional). Sin ellos el programa corre igual, solo que en silencio.

## Estructura

```
src/
  engineTester/   MainGameLoop: arma la escena y corre el ciclo principal
  entities/       Planet, Asteroid, Comet, Spaceship, OrbitCamera, Light…
  models/         Generadores de mallas y modelos con textura
  renderEngine/   Ventana, carga de VAO/VBO y texturas, renderizadores
  shaders/        Shaders GLSL (vertex y fragment) y sus clases
  audio/          Música y sonido 3D con OpenAL
  toolbox/        Matrices de transformación y vista
res/              Texturas PNG y modelo planeta.obj
docs/             Reporte técnico en PDF y capturas
```

## Documentación

El [reporte técnico completo](docs/reporte_sistema_solar.pdf) explica el diseño, las bases matemáticas (transformaciones homogéneas, proyección, modelo de Phong y leyes de Kepler) y los resultados.

---

Josué Emiliano Pacheco Díaz · Ingeniería Mecatrónica, UPIIH, IPN · [LinkedIn](https://www.linkedin.com/in/josue-emiliano-pacheco-díaz-636578187/)
